package com.DiscordBot.KotlinDiscordBot.money.dto

/**
 * 지갑 조회와 재산 순위에 사용하는 금액 정보다.
 *
 * @property memberId 길드에서 표시 이름을 찾을 때 쓰는 Discord 사용자 ID
 * @property totalWealth 마지막으로 저장한 총재산. 거래 직후에는 [cash]와 갱신 시점이 다를 수 있다.
 */
data class WalletDto(
    val id: Long? = null,
    val memberId: String,
    val cash: Long,
    val totalWealth: Long
)
