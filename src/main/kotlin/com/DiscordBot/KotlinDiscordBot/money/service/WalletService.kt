package com.DiscordBot.KotlinDiscordBot.money.service

import com.DiscordBot.KotlinDiscordBot.money.dto.WalletDto
import com.DiscordBot.KotlinDiscordBot.money.repository.WalletRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 저장된 현금과 총재산을 조회해 Discord 명령에 전달한다.
 * 지갑에 연결된 회원의 Discord ID를 읽으므로 트랜잭션 안에서 DTO로 변환한다.
 */
@Service
@Transactional(readOnly = true)
class WalletService(
    private val walletRepository: WalletRepository
) {
    private val log = LoggerFactory.getLogger(WalletService::class.java)

    /**
     * Discord userId로 지갑 정보를 조회해 DTO로 반환하는 함수입니다.
     * 로그에 남길 값과 반환할 값을 각각 조회하므로 한 번 호출할 때 저장소를 두 번 조회합니다.
     *
     * @return 반환 시점의 조회 결과에 해당하는 지갑 정보. 지갑이 없으면 `null`
     */
    fun getWalletByUserId(userId: String): WalletDto? {
        val getWallet = walletRepository.findByMemberUserId(userId)?.toDto()
        log.info("getWalletByUserId() -> $getWallet, $userId")
        return walletRepository.findByMemberUserId(userId)?.toDto()
    }

    /**
     * 총재산 기준 상위 10개 지갑 랭킹을 조회하는 함수입니다.
     * 저장된 총재산이 같은 지갑 사이에는 별도의 정렬 기준을 두지 않습니다.
     */
    fun getTop10Ranking(): List<WalletDto> {
        val getRanking = walletRepository.findTop10ByOrderByTotalWealthDesc()
            .map { it.toDto() }
        log.info("getTop10Ranking() -> $getRanking")
        return getRanking
    }
}
