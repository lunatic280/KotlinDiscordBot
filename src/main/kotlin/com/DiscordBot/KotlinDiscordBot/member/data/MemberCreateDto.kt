package com.DiscordBot.KotlinDiscordBot.member.data

/**
 * Discord 등록 이벤트에서 가져온 회원 정보다.
 *
 * @property userId 중복 등록을 판단하는 Discord 사용자 ID의 문자열 표현
 * @property nickname 등록 당시 길드 표시 이름. 멤버 정보가 없으면 계정 이름을 사용한다.
 */
data class MemberCreateDto(
    val userId: String,
    val username: String,
    val nickname: String
)
