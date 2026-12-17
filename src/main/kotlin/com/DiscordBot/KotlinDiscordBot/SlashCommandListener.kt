package com.DiscordBot.KotlinDiscordBot

import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import org.springframework.stereotype.Component

/**
 * Discord가 전달한 명령 이름으로 [SlashCommand]를 찾아 응답 처리를 맡긴다.
 * 매칭되는 명령이 없을 때만 리스너가 직접 요청자에게 오류를 알린다.
 */
@Component
class SlashCommandListener(private val commands: List<SlashCommand>) : ListenerAdapter() {

    // 같은 이름이 두 번 나오면 associateBy가 마지막 구현만 남기므로 명령 이름은 고유해야 한다.
    private val commandMap = commands.associateBy { it.name }

    // 들어온 슬래시 명령 이름에 맞는 명령 객체를 찾아 실행하는 이벤트 처리 함수입니다.
    override fun onSlashCommandInteraction(event: SlashCommandInteractionEvent) {
        val command = commandMap[event.name]
        if (command != null) {
            command.handle(event)
        } else {
            event.reply("Unknown command").setEphemeral(true).queue()
        }
    }
}
