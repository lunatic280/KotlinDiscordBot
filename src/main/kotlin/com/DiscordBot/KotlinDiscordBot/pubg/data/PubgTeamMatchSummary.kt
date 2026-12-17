package com.DiscordBot.KotlinDiscordBot.pubg.data

/**
 * 한 경기에서 조회 대상이 속한 팀의 순위와 팀원별 전투 기록을 묶는다.
 *
 * @property teamId 해당 매치의 `roster`에 기록된 팀 번호
 * @property totalDamage 참가자 상세 정보를 찾은 팀원들의 피해량을 소수점까지 합산한 값
 */
data class PubgTeamMatchSummary(
    val matchId: String,
    val teamId: Int,
    val rank: Int,
    val totalDamage: Double,
    val members: List<PubgTeamMemberSummary>
)


