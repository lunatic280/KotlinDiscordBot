package com.DiscordBot.KotlinDiscordBot.coin.service

import com.DiscordBot.KotlinDiscordBot.coin.data.TickerDto
import com.DiscordBot.KotlinDiscordBot.coin.util.Market
import com.DiscordBot.KotlinDiscordBot.member.data.MemberDto
import com.DiscordBot.KotlinDiscordBot.money.domain.Position
import com.DiscordBot.KotlinDiscordBot.money.domain.Wallet
import com.DiscordBot.KotlinDiscordBot.money.dto.PositionDto
import com.DiscordBot.KotlinDiscordBot.money.repository.PositionRepository
import com.DiscordBot.KotlinDiscordBot.money.repository.WalletRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

/**
 * 빗썸 시세를 조회하고, 호출자가 전달한 단가로 모의 거래를 처리한다.
 * 매매 명령은 시세를 받은 뒤 [buyCoin] 또는 [sellCoin]을 호출해 지갑과 포지션을 한 트랜잭션에서 변경한다.
 */
@Service
class CoinService(
    private val webClient: WebClient,
    private val walletRepository: WalletRepository,
    private val positionRepository: PositionRepository
) {

    private val log = LoggerFactory.getLogger(CoinService::class.java)

    /**
     * 단일 마켓의 현재 코인 시세를 빗썸 API에서 조회하는 함수입니다.
     *
     * 첫 번째 시세만 전달합니다. 빈 배열은 값 없이 완료되어 명령의 `onNext`와 `onError` 모두 실행되지 않습니다.
     */
    fun getCoin(market: Market): Mono<TickerDto> {
        return webClient.get()
            .uri { uriBuilder ->
                uriBuilder.path("/v1/ticker")
                    .queryParam("markets", market.code)
                    .build()
            }
            .retrieve()
            .bodyToFlux(TickerDto::class.java)
            .next()
            .doOnError { error -> log.warn("코인 시세 조회 실패: ${market.code}", error) }
    }

    /**
     * 여러 마켓의 현재가를 한 번에 조회해 마켓별 가격 맵으로 반환하는 함수입니다.
     *
     * 빈 목록은 요청 없이 빈 맵으로 돌려줍니다. 응답에서 [Market]에 없는 코드는 제외하며,
     * 요청 자체가 실패하면 오류를 기록한 뒤 구독자에게 전달합니다.
     */
    fun getCoinList(markets: List<Market>): Mono<Map<Market, Long>> {
        if (markets.isEmpty()) {
            return Mono.just(emptyMap())
        }

        val marketCodes = markets.joinToString(",") { it.code }

        return webClient.get()
            .uri { uriBuilder ->
                uriBuilder.path("/v1/ticker")
                    .queryParam("markets", marketCodes)
                    .build()
            }
            .retrieve()
            .bodyToFlux(TickerDto::class.java)
            .collectList()
            .map { tickers ->
                tickers.mapNotNull { ticker ->
                    val market = Market.fromCode(ticker.market)
                    if (market != null) {
                        market to ticker.trade_price  // 현재가 사용 (opening_price는 시가)
                    } else null
                }.toMap()
            }
            .doOnError { error -> log.warn("코인 시세 일괄 조회 실패", error) }
    }

    /**
     * 사용자의 지갑 현금을 차감하고 코인 포지션을 생성하거나 누적하는 구매 처리 함수입니다.
     * 같은 지갑과 마켓에 보유분이 있으면 이번 주문의 수량과 매수 금액을 더합니다.
     *
     * @param dto DB에서 발급한 회원 ID가 있는 회원 정보
     * @param count 명령에서 양수로 검증한 매수 수량
     * @param cost 코인 한 개의 매수 단가
     * @return 매수 후 전체 보유 수량과 누적 원가가 담긴 포지션
     * @throws IllegalArgumentException 매수 금액이 보유 현금을 초과하거나 음수인 경우
     */
    @Transactional
    fun buyCoin(dto: MemberDto, market: Market, count: Long, cost: Long): PositionDto {

        val findWallet = walletRepository.findByMemberId(dto.id!!)
        // 이 곱셈은 Long 범위 초과를 검사하지 않으므로 잔액 비교만으로 오버플로를 감지할 수 없다.
        val totalCost = cost * count

        if (findWallet.getCash() < totalCost) {
            throw IllegalArgumentException("보유 현금이 부족합니다.")
        }

        val position = Position(
            wallet = findWallet,
            market = market,
            marketCount = count,
            totalCost = totalCost
        )

        //데이터베이스에 position이 존재하지 않는다면 if문 안에서 처리
        val findPosition = positionRepository.findByWalletIdAndMarket(findWallet.id!!, market)
        val resultPosition: Position
        if (findPosition == null) {
            //포지션에서 산 내용 등록
            resultPosition = positionRepository.save(position)
            //보유 현급에서 코인값 차감
            findWallet.subtractCash(totalCost)
        } else {
            // 기존 포지션은 이 트랜잭션에서 조회한 엔티티라 변경 감지로 수량과 원가가 반영된다.
            //포지션에서 산 가격 설정
            findPosition.addTotalCost(totalCost)
            //코인 개수
            findPosition.addMarketCount(count)
            // 지갑에서 이번에 추가 매수한 금액만 차감
            findWallet.subtractCash(totalCost)
            resultPosition = findPosition
        }

        // totalWealth는 스케줄러가 1분마다 시장가로 업데이트함
        // 여기서 업데이트하면 시장가 이익/손실이 원가로 리셋됨

        return resultPosition.toDto()
    }

    /**
     * 사용자의 보유 코인을 매도하고 현금을 증가시키며 포지션을 갱신하는 판매 처리 함수입니다.
     * 매도 대금은 체결가로 계산하고 남은 보유분의 원가는 매도 수량 비율만큼 줄입니다.
     *
     * @param dto 지갑을 찾는 데 필요한 DB 회원 ID를 가진 회원 정보
     * @param count 명령에서 양수로 검증한 매도 수량
     * @param cost 코인 한 개의 매도 단가
     * @return 매도 후 포지션. 전량 매도 시 삭제 직전에 수량이 0인 상태로 변환한 DTO
     * @throws IllegalArgumentException 보유 포지션이 없거나 수량·원가 차감 조건을 위반한 경우
     */
    @Transactional
    fun sellCoin(dto: MemberDto, market: Market, count: Long, cost: Long): PositionDto {

        val findWallet = walletRepository.findByMemberId(dto.id!!)
        val findPosition = positionRepository.findByWalletIdAndMarket(findWallet.id!!, market)

        //판매 금액
        val totalCost = count * cost
        if (findPosition == null || findPosition.getMarketCount() < count) {
            throw IllegalArgumentException("코인을 구매하지 않았거나, 보유 개수보다 팔아야할 개수가 더 많습니다.")
        }

        //차감할 원가
        // 매도 전 수량을 분모로 사용한다. 정수 나눗셈으로 버린 소수 부분은 잔여 원가에 남는다.
        val costToSubtract = (findPosition.getTotalCost() * count) / findPosition.getMarketCount()


        findWallet.addCash(totalCost)
        findPosition.minMarketCount(count)
        findPosition.subtractCost(costToSubtract)

        val resultDto = findPosition.toDto()
        //position에 count가 없으면 엔티티 삭제
        if (findPosition.getMarketCount() == 0L) {
            positionRepository.delete(findPosition)
        }

        // totalWealth는 스케줄러가 1분마다 시장가로 업데이트함

        return resultDto
    }
}
