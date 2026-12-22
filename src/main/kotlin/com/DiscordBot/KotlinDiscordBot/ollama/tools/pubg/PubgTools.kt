package com.DiscordBot.KotlinDiscordBot.ollama.tools.pubg

import com.DiscordBot.KotlinDiscordBot.pubg.service.PubgService
import org.slf4j.LoggerFactory
import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.ai.tool.execution.ToolCallResultConverter
import org.springframework.stereotype.Component
import java.lang.reflect.Type

class PlainTextResultConverter : ToolCallResultConverter {
    override fun convert(result: Any?, returnType: Type?) = result as String
}

@Component
class PubgTools(
    private val pubgService: PubgService
) {
    @Tool(
        name = "get_pubg_match",
        description = "Steam 배그 닉네임으로 최근 한 경기의 팀 순위와 개인 킬, 피해량을 조회한다.",
        returnDirect = false,
        resultConverter = PlainTextResultConverter::class
    )
    fun getPubgMatch (
        @ToolParam(
            description = "사용자가 입력한 배그 닉네임 하나. 대소문자 유지"
        )
        nickname: String
    ): String {
        val name = nickname.trim()

        if (!name.matches(Regex("[A-Za-z0-9_-]{1,32}"))) {
            return "배그 닉네임 하나를 정확히 입력해주세요."
        }

        val match = try {
            pubgService.getMyLatestTeamSummary(name)
        } catch (e: Exception) {
            LoggerFactory.getLogger(javaClass)
                .warn("PUBG 조회 실패 {}", e.javaClass.simpleName)

            return "전적 조회에 실패했어요. 닉네임과 대소문자를 확인해 주세요."
        } ?: return "조회 가능한 경기가 없어요."


        val player = match.members.firstOrNull {
            it.name == name
        } ?: return "경기에서 해당 플레이어를 찾지 못했어요."

        return "$name | 팀 ${match.rank}위 | ${player.kills}킬 | 피해량 ${player.damageDealt.toInt()}"
    }
}