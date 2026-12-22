package com.DiscordBot.KotlinDiscordBot.ollama.commands

import com.DiscordBot.KotlinDiscordBot.command.SlashCommand
import com.DiscordBot.KotlinDiscordBot.ollama.service.OllamaService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withTimeout
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.interactions.DiscordLocale
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import kotlin.coroutines.cancellation.CancellationException

/**
 * [OllamaService]에서 받은 답변 조각을 누적해 하나의 Discord 원본 응답을 갱신한다.
 * [getCommandData]에 등록한 필수 옵션 `prompt`를 [handle]에서 읽는다.
 */
@Component
class AskOllamaCommand(
    private val ollamaService: OllamaService
) : SlashCommand {

    private val log = LoggerFactory.getLogger(javaClass)

    override val name = "askollama"
    override val description = "Ask Ollama"

    // 한 요청의 실패가 같은 스코프에서 처리 중인 다른 질문을 취소하지 않도록 한다.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // 이 명령의 동시 실행 한도는 모든 사용자를 합해 두 건이다. Ollama 서버의 병렬 추론 수는 별도로 설정한다.
    private val semaphore = Semaphore(2)

    /**
     * 빈 질문은 요청자에게만 안내하고, 유효한 질문은 Discord가 응답 유예를 승인한 뒤 처리한다.
     * 이미 두 건을 처리 중이면 새 요청을 대기시키지 않고 원본 응답에 안내를 남긴다.
     */
    override fun handle(event: SlashCommandInteractionEvent) {
        val prompt = event.getOption("prompt")
            ?.asString
            ?.trim()

        if (prompt.isNullOrBlank()) {
            event.reply("질문을 입력해주세요")
                .setEphemeral(true)
                .queue()
            return
        }

        event.deferReply().queue { hook ->
            scope.launch {

                // permit을 얻지 못한 요청은 finally의 release()를 거치지 않도록 먼저 종료한다.
                if (!semaphore.tryAcquire()) {
                    hook.editOriginal(
                        "현재 AI가 사용중입니다. 잠시 후 다시 시도해 주세요"
                    ).queue()

                    return@launch
                }

                try {
                    val answer = StringBuilder()
                    var lastUpdate = 0L

                    // 120초 제한에는 스트림 수집과 중간 편집 대기가 포함된다. 최종 편집은 이 구간 밖에서 진행한다.
                    withTimeout(120_000L) {
                        ollamaService.chat(prompt).collect { chunk ->
                            // 화면 갱신을 건너뛰는 동안에도 공백과 줄바꿈을 포함한 모든 조각을 보존한다.
                            answer.append(chunk)

                            val now = System.nanoTime()

                            // 중간 편집은 최소 1초 간격으로 요청하고, 편집이 끝난 뒤 다음 조각을 처리한다.
                            if (
                                answer.isNotEmpty() &&
                                now - lastUpdate >= 1_000_000_000L
                            ) {
                                hook.editOriginal(
                                    answer.toString().take(2000)
                                ).submit().await()

                                lastUpdate = now
                            }
                        }
                    }

                    // 마지막 갱신 후 1초 안에 수집이 끝나도 누적 답변의 앞 2,000자를 반영한다.
                    hook.editOriginal(
                        answer.toString()
                            .take(2000)
                            .ifBlank { "응답이 없습니다." }
                    ).submit().await()

                } catch (e: TimeoutCancellationException) {
                    hook.editOriginal(
                        "응답 시간이 초과되었습니다."
                    ).queue()
                } catch (e: CancellationException) {
                    // 외부에서 취소한 작업은 일반 요청 실패로 처리하지 않고 취소를 전파한다.
                    throw e
                } catch (e: Exception) {
                    log.error("Ollama 요청 실패: ", e)

                    hook.editOriginal(
                        "AI 요쳥에 실패했습니다."
                    ).queue()
                } finally {
                    // 성공 시 최종 편집이 끝난 뒤, 오류 시 안내를 전송 대기열에 넣은 뒤 permit을 반환한다.
                    semaphore.release()
                }
            }
        }
    }

    override fun getCommandData(): SlashCommandData {
        return Commands.slash(name, description)
            .setNameLocalization(
                DiscordLocale.KOREAN, "올라마질문"
            )
            .addOption(
                OptionType.STRING,
                "prompt",
                "질문할 내용",
                true
            )
    }
}