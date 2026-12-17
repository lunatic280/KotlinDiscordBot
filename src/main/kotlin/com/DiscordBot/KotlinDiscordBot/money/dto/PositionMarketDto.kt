package com.DiscordBot.KotlinDiscordBot.money.dto

import com.DiscordBot.KotlinDiscordBot.coin.util.Market

/** 내 재산 명령에서 시세를 조회하지 않고 종목별 보유 수량을 표시할 때 사용한다. */
data class PositionMarketDto(
    val market: Market,
    val marketCount: Long
)
