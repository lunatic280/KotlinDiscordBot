package com.DiscordBot.KotlinDiscordBot.pubg.data

/** 경기 참가자 한 명의 기록. 팀 피해량 합산과 표시 순서 결정에는 반올림 전 [damageDealt]를 사용한다. */
data class PubgTeamMemberSummary(
    val name: String,
    val damageDealt: Double,
    val kills: Int
)
