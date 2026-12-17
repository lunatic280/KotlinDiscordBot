package com.DiscordBot.KotlinDiscordBot.config

import com.DiscordBot.KotlinDiscordBot.SlashCommandListener
import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import moe.kyokobot.libdave.NativeDaveFactory
import moe.kyokobot.libdave.jda.LDJDADaveSessionFactory
import net.dv8tion.jda.api.JDA
import net.dv8tion.jda.api.JDABuilder
import net.dv8tion.jda.api.audio.AudioModuleConfig
import net.dv8tion.jda.api.audio.dave.DaveSessionFactory
import net.dv8tion.jda.api.entities.Activity
import net.dv8tion.jda.api.events.session.ReadyEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData
import net.dv8tion.jda.api.requests.GatewayIntent
import net.dv8tion.jda.api.utils.ChunkingFilter
import net.dv8tion.jda.api.utils.MemberCachePolicy
import net.dv8tion.jda.api.utils.cache.CacheFlag
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * JDA에 이벤트 리스너를 연결하고 준비 이벤트가 오면 [SlashCommand] 목록을 Discord에 등록한다.
 *
 * @param guildId 비어 있거나 공백이면 전역에 등록한다. 그 외에는 지정한 길드만 갱신한다.
 */
@Configuration
class JdaConfig(
    @Value("\${discord.token}") private val token: String,
    @Value("\${discord.guild-id:}") private val guildId: String,
) {
    private val log = LoggerFactory.getLogger(JdaConfig::class.java)

    /**
     * Discord JDA 클라이언트를 구성하고 슬래시 명령과 준비 이벤트 리스너를 등록하는 함수입니다.
     * 이 빈이 생성된 뒤에도 Discord 연결 준비와 명령 갱신은 비동기로 진행될 수 있습니다.
     */
    @Bean
    fun jda(
        slashListener: SlashCommandListener,
        commands: List<SlashCommand>,
        daveSessionFactory: DaveSessionFactory,
    ): JDA {
        val jda = JDABuilder.createDefault(token)
            .setAudioModuleConfig(
                AudioModuleConfig()
                    .withDaveSessionFactory(daveSessionFactory)
            )
            .enableIntents(
                GatewayIntent.GUILD_VOICE_STATES,
                GatewayIntent.GUILD_MEMBERS,
            )
            .enableCache(CacheFlag.VOICE_STATE)
            .setMemberCachePolicy(MemberCachePolicy.VOICE)
            .setChunkingFilter(ChunkingFilter.ALL)
            .setActivity(Activity.playing("Type /ping"))
            .addEventListeners(slashListener, object : ListenerAdapter() {
                // JDA 준비 완료 시 현재 애플리케이션의 슬래시 명령들을 Discord에 갱신하는 함수입니다.
                override fun onReady(event: ReadyEvent) {
                    // 배포 스크립트는 이 문구로 연결 준비를 확인한다. 명령 갱신 요청은 이후에 전송된다.
                    log.info("Discord JDA ready. selfUserId={}", event.jda.selfUser.id)
                    val commandData: List<SlashCommandData> = commands.map { it.getCommandData() }
                    if (guildId.isBlank()) {
                        log.info("Registering {} global slash commands", commandData.size)
                        event.jda.updateCommands().addCommands(commandData).queue()
                        return
                    }

                    val guild = event.jda.getGuildById(guildId)
                    if (guild == null) {
                        // 지정한 길드를 찾지 못했을 때 전역 등록으로 전환하면 명령 공개 범위가 달라진다.
                        log.warn("Cannot register guild slash commands. guildId={} was not found", guildId)
                        return
                    }

                    log.info("Registering {} guild slash commands. guildId={}", commandData.size, guildId)
                    guild.updateCommands().addCommands(commandData).queue()
                }
            })
            .build()
        return jda
    }

    // Discord 음성 암호화에 사용할 Dave 세션 팩토리 빈을 생성하는 함수입니다.
    @Bean
    fun daveSessionFactory(): DaveSessionFactory =
        LDJDADaveSessionFactory(NativeDaveFactory())
}
