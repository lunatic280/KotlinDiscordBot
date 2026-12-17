package com.DiscordBot.KotlinDiscordBot.pubg.data

/**
 * PUBG 등록 정보에서 회원과 플레이어의 연결을 나타낸다.
 *
 * @property id 회원과 플레이어의 연결을 식별하는 값
 * @property playerId 플레이어 이름 검색에 쓰는 문자열
 * @property memberId 연결 대상 회원의 숫자 식별자
 */
data class PubgPlayerDto(
    val id: Long? = null,
    val playerId: String,
    val memberId: Long
)
