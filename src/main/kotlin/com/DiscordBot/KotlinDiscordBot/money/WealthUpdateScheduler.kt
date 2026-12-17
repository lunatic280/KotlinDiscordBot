package com.DiscordBot.KotlinDiscordBot.money

import com.DiscordBot.KotlinDiscordBot.coin.service.CoinService
import com.DiscordBot.KotlinDiscordBot.coin.util.Market
import com.DiscordBot.KotlinDiscordBot.money.repository.PositionRepository
import com.DiscordBot.KotlinDiscordBot.money.repository.WalletRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Duration


/**
 * 매매 시점과 관계없이 1분마다 지갑의 총재산을 다시 평가한다.
 * 같은 마켓을 보유한 여러 지갑에 한 번 조회한 체결가를 공통으로 적용한다.
 */
@Component
class WealthUpdateScheduler(
    private val walletRepository: WalletRepository,
    private val positionRepository: PositionRepository,
    private val coinService: CoinService
) {
    private val log = LoggerFactory.getLogger(WealthUpdateScheduler::class.java)


    /**
     * 모든 지갑의 코인 평가액과 총재산을 주기적으로 재계산하는 스케줄러 함수입니다.
     *
     * 포지션 조회부터 시세 응답 대기, 지갑 갱신까지 하나의 트랜잭션에서 처리합니다.
     * 시세 요청이 실패하거나 30초 대기 시간을 초과하면 지갑을 갱신하기 전에 예외를 기록하고 종료합니다.
     */
    @Scheduled(fixedRate = 60_000) //1분
    @Transactional
    fun updateAllWealth() {
        log.info("총 재산 일괄 업데이트 시작")

        try {
            val allPositions = positionRepository.findAll()
            log.info("조회된 포지션 수: ${allPositions.size}")

            // 포지션이 없어도 지갑 업데이트는 진행 (코인 전량 판매 시에도 업데이트 필요)
            val prices: Map<Market, Long> = if (allPositions.isNotEmpty()) {
                val markets = allPositions.map { it.market }.distinct()
                log.info("조회할 마켓: $markets")
                val result = coinService.getCoinList(markets)
                    .block(Duration.ofSeconds(30)) ?: emptyMap()
                log.info("조회된 가격: $result")
                result
            } else {
                emptyMap()
            }

            //지갑별로 포지션 나눔
            val positionsByWallet = allPositions.groupBy { it.wallet.id }
            log.info("지갑별 포지션 그룹: ${positionsByWallet.keys}")

            // 모든 지갑 업데이트 (포지션 유무와 관계없이)
            val wallets = walletRepository.findAll()
            if (wallets.isEmpty()) {
                log.info("업데이트할 지갑이 없습니다.")
                return
            }

            wallets.forEach { wallet ->
                val walletPositions = positionsByWallet[wallet.id] ?: emptyList()
                log.info("지갑 ${wallet.id}: 포지션 ${walletPositions.size}개")

                val coinValue = walletPositions.sumOf { position ->
                    // 조회에 성공해도 응답에서 빠진 마켓은 이번 평가에 0원으로 반영한다.
                    val price = prices[position.market] ?: 0L
                    val value = position.getMarketCount() * price
                    log.info("  - ${position.market}: ${position.getMarketCount()}개 × ${price}원 = ${value}원")
                    value
                }

                val oldWealth = wallet.getTotalWealth()
                wallet.updateTotalWealth(coinValue)
                log.info("지갑 ${wallet.id}: 코인가치=${coinValue}, 현금=${wallet.getCash()}, 총재산: ${oldWealth} → ${wallet.getTotalWealth()}")
            }
            walletRepository.saveAll(wallets)

            log.info("총 재산 업데이트 완료: ${wallets.size}개 지갑")

        } catch (e: Exception) {
            // 갱신 도중 발생한 예외도 여기서 처리하므로 이 로그만으로 전체 롤백 여부를 판단할 수 없다.
            log.error("총 재산 업데이트 실패", e)
        }
    }
}
