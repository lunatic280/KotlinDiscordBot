package com.DiscordBot.KotlinDiscordBot.gemma.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration


/** `gemma` 설정을 [GemmaProperties] 빈으로 등록해 모델 호출에 필요한 값을 한곳에서 주입한다. */
@Configuration
@EnableConfigurationProperties(GemmaProperties::class)
class GemmaConfig {
}