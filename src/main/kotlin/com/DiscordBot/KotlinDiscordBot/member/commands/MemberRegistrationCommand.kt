package com.DiscordBot.KotlinDiscordBot.member.commands

import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import com.DiscordBot.KotlinDiscordBot.member.data.MemberCreateDto
import com.DiscordBot.KotlinDiscordBot.member.service.MemberService
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.interactions.DiscordLocale
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData
import org.springframework.stereotype.Component

/**
 * 명령을 보낸 Discord 계정으로 회원 등록을 요청하고 결과는 요청자에게만 보여 준다.
 * 길드가 달라도 같은 계정이면 기존 등록으로 처리한다.
 */
@Component
class MemberRegistrationCommand(
    private val memberService: MemberService
): SlashCommand {
    override val name: String = "registration"
    override val description: String = "member registration"

    // Discord 사용자 정보를 기반으로 멤버 등록을 처리하는 함수입니다.
    override fun handle(event: SlashCommandInteractionEvent) {
        val user = event.user
        val member = event.member

        val userId = user.idLong
        val username = user.name
        // 길드 멤버 정보가 없는 이벤트에서도 등록할 수 있도록 계정 이름을 대체값으로 쓴다.
        val nickname = member?.effectiveName ?: username

        val memberCreateDto = MemberCreateDto(
            userId = userId.toString(),
            username = username,
            nickname = nickname
        )

        val savedMember = memberService.memberRegistration(memberCreateDto)

        if (savedMember == null) {
            event.reply("이미 등록했습니다").setEphemeral(true).queue()
            return
        }

        event.reply("등록에 성공했습니다.").setEphemeral(true).queue()
    }

    // 멤버 등록 슬래시 명령의 이름과 설명을 생성하는 함수입니다.
    override fun getCommandData(): SlashCommandData {
        return Commands.slash(name, description)
            .setNameLocalization(DiscordLocale.KOREAN, "등록")
            .setDescriptionLocalization(DiscordLocale.KOREAN, "멤버로 등록해 여러가지 기능을 즐겨보세요!")
    }
}
