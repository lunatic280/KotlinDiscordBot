package com.DiscordBot.KotlinDiscordBot.notification.command

import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.interactions.DiscordLocale
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.OptionData
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData
import org.springframework.stereotype.Component

/** 주소 등록 기능을 구현하기 전까지 입력에 따라 안내 문구만 제공한다. */
@Component
class RegistrationUrlCommand : SlashCommand {
    override val name: String = "registrationurl"
    override val description: String = "registration url"

    /** 빈 입력과 미구현 안내를 구분해 요청자에게만 답한다. 입력한 주소에 접속하거나 저장하지 않는다. */
    override fun handle(event: SlashCommandInteractionEvent) {
        val input = event.getOption("url")?.asString?.trim()
        if (input.isNullOrBlank()) {
            event.reply("URL 내용이 없습니다.").setEphemeral(true).queue()
            return
        }
        event.reply("URL 등록 기능은 아직 구현 중입니다.").setEphemeral(true).queue()
    }

    /** 필수 문자열 옵션도 공백만 들어올 수 있어 [handle]에서 내용을 다시 확인한다. */
    override fun getCommandData(): SlashCommandData {
        return Commands.slash(name, description)
            .setNameLocalization(DiscordLocale.KOREAN, "주소등록")
            .setDescriptionLocalization(DiscordLocale.KOREAN, "보고싶은 페이지를 등록하세요.")
            .addOptions(
                OptionData(OptionType.STRING, "url", "page", true)
                    .setNameLocalization(DiscordLocale.KOREAN, "주소")
                    .setDescriptionLocalization(DiscordLocale.KOREAN, "URL주소를 입력하세요")
            )
    }
}
