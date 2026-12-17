package com.DiscordBot.KotlinDiscordBot.coin.data

import kotlinx.serialization.Serializable

/**
 * 빗썸 `/v1/ticker` 응답에서 한 마켓의 가격과 등락 정보를 담는다.
 *
 * @property trade_price 매수·매도 단가와 지갑 평가에 사용하는 최근 체결가
 * @property signed_change_rate 부호를 포함한 등락 비율. 예를 들어 `-0.01`은 1% 하락이다.
 * @property market [com.DiscordBot.KotlinDiscordBot.coin.util.Market.code]와 대조할 마켓 코드
 */
@Serializable
data class TickerDto(
    val opening_price: Long,
    val low_price: Long,
    val high_price: Long,
    val trade_price: Long,
    val change_rate: Double? = null,
    val signed_change_rate: Double? = null,
    val prev_closing_price: Long? = null,
    val change: String,
    val market: String
)

/**
 * API 응답의 등락률을 퍼센트 값으로 변환해 보여주는 확장 함수입니다.
 *
 * 부호 있는 비율을 우선하고, 절댓값만 있으면 `change`로 부호를 정합니다.
 * 두 비율이 모두 없으면 전일 종가 대비 변동률을 계산합니다.
 *
 * @return 퍼센트 단위의 등락률. 대체 계산에 필요한 전일 종가가 없거나 0 이하면 `null`
 */
fun TickerDto.showRate(): Double? {
    signed_change_rate?.let { return it * 100 }

    if (change_rate != null) {
        val base = change_rate * 100
        return when (change.uppercase()) {
            "FALL" -> -base
            "RISE" -> +base
            else -> 0.0
        }
    }

    if (prev_closing_price != null && prev_closing_price > 0L) {
        val pct = (trade_price - prev_closing_price).toDouble() / prev_closing_price * 100
        return pct
    }

    return null
}
