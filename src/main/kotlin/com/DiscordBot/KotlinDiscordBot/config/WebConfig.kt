package com.DiscordBot.KotlinDiscordBot.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

/**
 * 시세 조회에는 빗썸용 [WebClient]를 제공하고 PUBG와 Gemma에는 빌더를 제공한다.
 * 같은 빌더 빈의 설정을 바꾸므로 생성 순서에 따라 뒤에 만든 클라이언트가
 * 다른 API의 기본 헤더까지 이어받을 수 있다.
 */
@Configuration
class WebConfig {

    // 공통 WebClient를 만들 때 사용할 Builder 빈을 생성하는 함수입니다.
    @Bean
    fun webClientBuilder(): WebClient.Builder = WebClient.builder()

    // 빗썸 API 기본 URL과 헤더가 설정된 WebClient 빈을 생성하는 함수입니다.
    @Bean
    fun webClient(builder: WebClient.Builder): WebClient =
        builder
        .baseUrl("https://api.bithumb.com")
        .defaultHeader("accept", "application/json")
            .build()

}
