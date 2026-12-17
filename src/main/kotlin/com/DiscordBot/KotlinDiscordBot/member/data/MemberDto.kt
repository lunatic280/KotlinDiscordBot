package com.DiscordBot.KotlinDiscordBot.member.data

import java.time.LocalDate

/**
 * 회원 조회와 모의 거래에서 사용하는 회원 정보다.
 *
 * @property id DB가 발급하는 회원 기본 키. 매매 시 지갑을 조회하려면 이 값이 필요하다.
 * @property userId Discord 이벤트의 사용자와 회원을 연결하는 외부 식별자
 * @property lastDailyReward 마지막 일일 보상일. 신규 회원은 기록이 없어 `null`이다.
 */
data class MemberDto(
    val id: Long? = null,
    val username: String,
    val userId: String,
    val nickname: String,
    val level: Long,
    val lastDailyReward: LocalDate?
)
