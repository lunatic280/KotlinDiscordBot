package com.DiscordBot.KotlinDiscordBot.pubg.commands

import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import com.DiscordBot.KotlinDiscordBot.member.service.MemberService
import com.DiscordBot.KotlinDiscordBot.pubg.service.PubgService
import com.DiscordBot.KotlinDiscordBot.pubg.utils.PubgUtils
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.interactions.DiscordLocale
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.awt.Color

/** 명령을 호출한 회원이 미리 등록한 PUBG 이름으로 최근 경기의 팀 전적을 조회한다. */
@Component
class BattleGroundRecordResearch(
    private val memberService: MemberService,
    private val pubgService: PubgService,
    private val pubgUtils: PubgUtils
): SlashCommand {
    private val log = LoggerFactory.getLogger(BattleGroundRecordResearch::class.java)
    private val objectMapper = jacksonObjectMapper()
    override val name: String = "battlegroundrecordresearch"
    override val description: String = "research match information"

    /**
     * 회원 여부를 확인한 뒤 등록된 이름으로 PUBG API를 조회한다.
     * 미가입·매치 없음 안내는 호출자만 볼 수 있고, 조회한 팀 전적은 공개한다.
     */
    override fun handle(event: SlashCommandInteractionEvent) {
        val userId = event.user.idLong
        val existUser = memberService.existsMember(userId.toString())
        if (!existUser) {
            log.warn("member is not exist")
            event.reply("등록이 필요합니다").setEphemeral(true).queue()
            return
        }
        // 회원 가입과 PUBG 이름 등록은 별개다. 여기부터는 해당 회원의 PUBG 연결 정보가 필요하다.
        val playerResponse = pubgService.getPlayersInfo(userId.toString())
        log.info("findUserName: $playerResponse")
        val playerRoot = objectMapper.readTree(playerResponse)
        log.info("findPlayerRoot: $playerRoot")
        // 매치의 참가자 이름과 정확히 대조할 수 있도록 API가 돌려준 이름을 사용한다.
        val playerName = playerRoot["data"][0]["attributes"]["name"].asText()
        log.info("playerName: $playerName")
        val result = pubgService.getMyLatestTeamSummary(playerName)

        if (result == null) {
            event.reply("최근에 플레이한 전적이 없습니다.")
                .setEphemeral(true)
                .queue()
            return
        }
        val embed = pubgUtils.makeGraphEmbed(result)
        event.replyEmbeds(embed.build())
            .setEphemeral(false)
            .queue()
    }

    // 배틀그라운드 매치 검색 슬래시 명령의 이름과 설명을 생성하는 함수입니다.
    override fun getCommandData(): SlashCommandData {
        return Commands.slash(name, description)
            .setNameLocalization(DiscordLocale.KOREAN, "내매치검색")
            .setDescriptionLocalization(DiscordLocale.KOREAN, "최근 매치 정보를 가져옵니다.")
    }
}
