package com.DiscordBot.KotlinDiscordBot.ollama.service

import com.DiscordBot.KotlinDiscordBot.ollama.tools.pubg.PubgTools
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.springframework.ai.chat.client.ChatClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import java.util.concurrent.Semaphore

/** 한국어 응답 지침과 사용자 질문을 [ChatClient]에 전달하고 답변을 문자열 조각으로 제공한다. */
@Service
class OllamaService(
    chatClientBuilder: ChatClient.Builder,
    private val pubgTools: PubgTools
) {

    private val chatClient = chatClientBuilder.build()

    /**
     * 반환된 [Flow]를 수집할 때 Spring AI 응답 스트림을 구독한다.
     * 호출자는 `collect`가 끝날 때까지 세마포어의 permit을 유지해 스트리밍 중인 요청 수를 제한한다.
     */
    fun chat(message: String): Flow<String> {
        return chatClient.prompt()
            .system(
                """
                한국어로 짧게 답해.

                배그 최근 경기 조회는 get_pubg_match를 사용해.
                닉네임은 그대로 전달해.
                닉네임이 없으면 물어보고, 전적을 지어내지 마.
                일반 질문에는 도구를 쓰지 마.
                """.trimIndent()
            )
            .user(message)
            .tools(pubgTools)
            .stream()
            .content()
            .asFlow()
    }
}