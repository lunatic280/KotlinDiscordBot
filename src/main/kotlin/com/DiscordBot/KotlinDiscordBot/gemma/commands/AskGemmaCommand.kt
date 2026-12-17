package com.DiscordBot.KotlinDiscordBot.gemini.commands

import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import com.DiscordBot.KotlinDiscordBot.gemma.service.GemmaService
import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.interactions.DiscordLocale
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.OptionData
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.awt.Color
import java.time.Duration
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeoutException

/** [GemmaService]의 답변을 Discord 임베드에 담고 요청 ID로 모델 호출과 전송 시간을 연결한다. */
@Component
class AskGeminiCommand(
    private val geminiService: GemmaService
) : SlashCommand {
    private val log = LoggerFactory.getLogger(AskGeminiCommand::class.java)

    override val name: String = "askgemini"
    override val description: String = "AskGemini"

    /**
     * 빈 질문에는 호출자에게만 즉시 답하고, 유효한 질문은 응답 유예에 성공한 뒤 처리한다.
     * 모델의 답변은 최대 4,000자까지 임베드에 담고, 오류 메시지는 hook에 비공개 전송을 요청한다.
     */
    override fun handle(event: SlashCommandInteractionEvent) {
        val commandStartedAt = System.nanoTime()
        val requestId = UUID.randomUUID().toString().take(8)

        val prompt = event.getOption("prompt")?.asString?.trim()
        val inputReadMs = elapsedMs(commandStartedAt)

        if (prompt.isNullOrBlank()) {
            event.reply("질문 내용이 비었습니다.").setEphemeral(true).queue()
            return
        }

        val deferStartedAt = System.nanoTime()
        event.deferReply().queue(
            {
                val discordDeferMs = elapsedMs(deferStartedAt)
                val serviceObservedStartedAt = System.nanoTime()

                // 기본 모델과 대체 모델 호출이 30초를 공유한다. Discord 응답 유예와 전송 시간은 별도로 측정한다.
                geminiService.generateText(prompt, requestId)
                    .timeout(Duration.ofSeconds(30))
                    .subscribe(
                        { result ->
                            val serviceObservedMs = elapsedMs(serviceObservedStartedAt)
                            val embedBuildStartedAt = System.nanoTime()
                            val modelCallSummary = result.timing.modelCalls.joinToString(" + ") {
                                "${it.model} total=${formatMs(it.elapsedMs)}ms/" +
                                    "http=${formatMs(it.httpAndBodyMs)}ms/" +
                                    "json=${formatMs(it.responseJsonParseMs)}ms"
                            }

                            val embed = EmbedBuilder()
                                .setColor(Color(0x4285F4))
                                .setTitle("Gemini 답변")
                                .setDescription(result.answer.take(4000))
                                .setFooter(
                                    "AI 처리: ${formatMs(result.timing.serviceTotalMs)}ms",
                                )
                                .build()
                            val embedBuildMs = elapsedMs(embedBuildStartedAt)
                            val discordSendStartedAt = System.nanoTime()

                            event.hook.sendMessageEmbeds(embed).queue(
                                {
                                    val discordSendMs = elapsedMs(discordSendStartedAt)
                                    // 성공 경로에서는 Discord가 전송을 확인한 시점까지 전체 처리 시간에 포함한다.
                                    val endToEndMs = elapsedMs(commandStartedAt)

                                    log.info(
                                        "[{}] timing input={}ms, discordDefer={}ms, " +
                                            "requestBuild={}ms, requestJsonSerialize={}ms, " +
                                            "modelCalls=[{}], " +
                                            "responseExtract={}ms, service={}ms, " +
                                            "serviceObserved={}ms, embedBuild={}ms, " +
                                            "discordSend={}ms, endToEnd={}ms",
                                        requestId,
                                        formatMs(inputReadMs),
                                        formatMs(discordDeferMs),
                                        formatMs(result.timing.requestBuildMs),
                                        formatMs(result.timing.requestJsonSerializeMs),
                                        modelCallSummary,
                                        formatMs(result.timing.responseExtractMs),
                                        formatMs(result.timing.serviceTotalMs),
                                        formatMs(serviceObservedMs),
                                        formatMs(embedBuildMs),
                                        formatMs(discordSendMs),
                                        formatMs(endToEndMs),
                                    )
                                },
                                { sendError ->
                                    log.error(
                                        "[{}] Discord response send failed after {}ms",
                                        requestId,
                                        formatMs(elapsedMs(discordSendStartedAt)),
                                        sendError,
                                    )
                                },
                            )
                        },
                        { error ->
                            val serviceObservedMs = elapsedMs(serviceObservedStartedAt)
                            val endToEndMs = elapsedMs(commandStartedAt)

                            log.error(
                                "[{}] Gemini request failed. input={}ms, discordDefer={}ms, " +
                                    "serviceObserved={}ms, endToEnd={}ms",
                                requestId,
                                formatMs(inputReadMs),
                                formatMs(discordDeferMs),
                                formatMs(serviceObservedMs),
                                formatMs(endToEndMs),
                                error,
                            )

                            val message = when (error) {
                                is TimeoutException -> "Gemini 응답 시간이 초과되었습니다."
                                else -> "Gemini 호출에 실패했습니다: ${error.message ?: "unknown error"}"
                            }
                            event.hook.sendMessage(message).setEphemeral(true).queue()
                        },
                    )
                },
            { error ->
                log.error(
                    "[{}] Discord defer failed after {}ms",
                    requestId,
                    formatMs(elapsedMs(deferStartedAt)),
                    error,
                )
            },
        )
    }

    /** 한국어로 표시되는 `제미나이질문`의 기본 명령 이름은 `askgemini`, 필수 질문 옵션은 `prompt`다. */
    override fun getCommandData(): SlashCommandData {
        return Commands.slash(name, description)
            .setNameLocalization(DiscordLocale.KOREAN, "제미나이질문")
            .setDescriptionLocalization(DiscordLocale.KOREAN, "Gemini에게 질문합니다.")
            .addOptions(
                OptionData(OptionType.STRING, "prompt", "question", true)
                    .setNameLocalization(DiscordLocale.KOREAN, "질문")
                    .setDescriptionLocalization(DiscordLocale.KOREAN, "Gemini에게 물어볼 내용을 입력하세요.")
            )
    }

    private fun elapsedMs(startedAt: Long): Double =
        (System.nanoTime() - startedAt) / 1_000_000.0

    private fun formatMs(value: Double): String =
        String.format(Locale.US, "%.3f", value)
}
