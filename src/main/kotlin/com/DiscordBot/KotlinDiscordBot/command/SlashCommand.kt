package com.DiscordBot.KotlinDiscordBot.command

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData

/**
 * 하나의 구현체가 Discord에 등록할 옵션과 실제 이벤트 처리 방식을 함께 정의한다.
 *
 * [getCommandData]에 등록한 기본 이름은 [name]과 일치해야 리스너가 [handle]로 전달할 수 있다.
 * 옵션도 화면에 표시되는 번역명 대신 등록할 때 지정한 키로 조회한다.
 */
interface SlashCommand {
    val name: String
    val description: String
    // 슬래시 명령 이벤트를 실제로 처리하는 함수입니다.
    fun handle(event: SlashCommandInteractionEvent)
    // Discord에 등록할 슬래시 명령 메타데이터를 만드는 함수입니다.
    fun getCommandData(): SlashCommandData
}
