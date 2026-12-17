package com.DiscordBot.KotlinDiscordBot.money.dto

import com.DiscordBot.KotlinDiscordBot.coin.util.Market

/**
 * 거래 처리 직후의 포지션을 담는다.
 *
 * @property cost 남아 있는 수량 전체의 매수 원가
 */
data class PositionDto(
    val id: Long,
    val walletId: Long,
    val market: Market,
    val marketCount: Long,
    val cost: Long
)
