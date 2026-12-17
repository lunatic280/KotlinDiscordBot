package com.DiscordBot.KotlinDiscordBot.pubg.commands

import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import com.DiscordBot.KotlinDiscordBot.member.service.MemberService
import com.DiscordBot.KotlinDiscordBot.pubg.service.PubgService
import jakarta.persistence.EntityExistsException
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.interactions.DiscordLocale
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.OptionData
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * 회원의 Discord 계정에 PUBG 검색용 이름을 연결한다.
 * `playerid` 옵션으로 받은 값은 이후 Steam 서버의 플레이어 이름 필터에 사용한다.
 */
@Component
class BattlegroundsRegistration(
    private val memberService: MemberService,
    private val pubgService: PubgService
) : SlashCommand {
    private val log = LoggerFactory.getLogger(BattlegroundsRegistration::class.java)

    override val name: String = "pubgregistration"
    override val description: String = "pubg registration"

    // PUBG 플레이어 ID 등록 명령을 검증하고 사용자 계정에 연결하는 함수입니다.
    override fun handle(event: SlashCommandInteractionEvent) {
        val inputPlayerId = event.getOption("playerid")?.asString?.trim()
        val userId = event.user.idLong.toString()
        log.info("pubgregistration command called. userId={}, inputPlayerId={}", userId, inputPlayerId)

        if (inputPlayerId.isNullOrBlank()) {
            log.warn("pubgregistration rejected. userId={}, reason=blank_player_id", userId)
            event.reply("Please enter a player ID.").setEphemeral(true).queue()
            return
        }

        if (!memberService.existsMember(userId)) {
            log.warn("pubgregistration rejected. userId={}, reason=member_not_found", userId)
            event.reply("Member not found. Please register first.").setEphemeral(true).queue()
            return
        }

        try {
            // 회원과 이름의 연결만 저장한다. 실제 PUBG 계정 조회는 전적 검색 시점에 이뤄진다.
            pubgService.registrationPlayer(userId, inputPlayerId)
            log.info("pubgregistration success. userId={}, playerId={}", userId, inputPlayerId)
            event.reply("PUBG player ID registered.").setEphemeral(true).queue()
        } catch (e: EntityExistsException) {
            log.warn("pubgregistration duplicated. userId={}, playerId={}", userId, inputPlayerId)
            event.reply("This player ID is already registered.").setEphemeral(true).queue()
        } catch (e: Exception) {
            log.error("pubgregistration failed. userId={}, playerId={}", userId, inputPlayerId, e)
            event.reply("Registration failed.").setEphemeral(true).queue()
        }
    }

    // PUBG 등록 슬래시 명령의 이름, 설명, 옵션 정보를 생성하는 함수입니다.
    override fun getCommandData(): SlashCommandData {
        return Commands.slash(name, description)
            .setNameLocalization(DiscordLocale.KOREAN, "배그등록")
            .setDescriptionLocalization(DiscordLocale.KOREAN, "배그 아이디를 등록하세요")
            .addOptions(
                OptionData(OptionType.STRING, "playerid", "PUBG player id", true)
                    .setNameLocalization(DiscordLocale.KOREAN, "플레이어id")
                    .setDescriptionLocalization(DiscordLocale.KOREAN, "플레이어 아이디를 입력하세요")
            )
    }
}
