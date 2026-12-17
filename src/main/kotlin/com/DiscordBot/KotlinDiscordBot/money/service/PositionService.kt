package com.DiscordBot.KotlinDiscordBot.money.service

import com.DiscordBot.KotlinDiscordBot.money.dto.PositionMarketDto
import com.DiscordBot.KotlinDiscordBot.money.repository.PositionRepository
import com.DiscordBot.KotlinDiscordBot.money.repository.WalletRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** 지갑 PK에 속한 포지션을 보유 목록으로 변환한다. 전량 매도해 남은 포지션이 없으면 빈 목록을 반환한다. */
@Service
@Transactional(readOnly = true)
class PositionService(
    private val positionRepository: PositionRepository
) {

    // 지갑 ID로 보유 마켓과 수량 목록을 조회하는 함수입니다.
    fun getPositionMarketList(walletId: Long): List<PositionMarketDto> {
        val findWallet = positionRepository.findByWalletId(walletId)
        val makeList = findWallet.map { PositionMarketDto(it.market, it.getMarketCount()) }
        //TODO 나중에 현재 평가 가격 추가
        return makeList
    }
}
