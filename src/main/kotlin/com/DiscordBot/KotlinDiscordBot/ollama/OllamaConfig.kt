package com.DiscordBot.KotlinDiscordBot.ollama

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.Semaphore

/** Ollama 작업에 사용할 코루틴 디스패처와 Java 세마포어를 스프링 빈으로 등록한다. */
@Configuration
class OllamaConfig {
    // 병렬 실행을 두 개로 제한해도 I/O 대기로 중단된 코루틴은 더 많을 수 있다.
    @Bean
    fun ioDispatcher(): CoroutineDispatcher =
        Dispatchers.IO.limitedParallelism(2)

    // AskOllamaCommand는 자체 코루틴 세마포어를 사용하므로 이 빈의 permit 수를 바꿔도 명령의 동시 실행 한도는 그대로다.
    @Bean
    fun ollamaSemaphore() = Semaphore(2)

}