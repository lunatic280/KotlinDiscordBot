package com.DiscordBot.KotlinDiscordBot.money.repository

import com.DiscordBot.KotlinDiscordBot.coin.util.Market
import com.DiscordBot.KotlinDiscordBot.money.domain.Position
import com.DiscordBot.KotlinDiscordBot.money.domain.Wallet
import com.DiscordBot.KotlinDiscordBot.money.dto.PositionDto
import org.springframework.data.jpa.repository.JpaRepository

/**
 * 거래 시 지갑별로 매수분을 합칠 포지션을 찾는다.
 * [findByWalletIdAndMarket]가 `null`을 반환하면 매수는 신규 포지션을 만들고 매도는 거부한다.
 */
interface PositionRepository : JpaRepository<Position, Long> {
    // 지갑 ID와 마켓으로 단일 포지션을 조회하는 Spring Data JPA 파생 쿼리 함수입니다.
    fun findByWalletIdAndMarket(walletId: Long, market: Market): Position?
    // 지갑 ID에 속한 모든 포지션을 조회하는 Spring Data JPA 파생 쿼리 함수입니다.
    fun findByWalletId(walletId: Long): List<Position>
}
