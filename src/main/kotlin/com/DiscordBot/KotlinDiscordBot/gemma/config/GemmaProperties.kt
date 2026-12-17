package com.DiscordBot.KotlinDiscordBot.gemma.config

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * 모델 요청에 사용할 API 접속 정보와 공통 지시문을 `gemma` 설정에서 읽는다.
 *
 * @property apiKey 빈 값으로도 설정 객체를 만들 수 있지만 요청을 구독할 때 키를 검사한다.
 * @property systemPrompt 앞뒤 공백을 제거한 값이 비어 있으면 요청에서 `system_instruction`을 생략한다.
 */
@ConfigurationProperties(prefix = "gemma")
data class GemmaProperties(
    val apiKey: String = "",
    val baseUrl: String = "https://generativelanguage.googleapis.com",
    val systemPrompt: String = "너는 Discord 봇에서 동작하는 한국어 AI 어시스턴트입니다.\n" +
            "항상 사용자에게 보여줄 최종 답변만 한국어로 작성하세요.\n" +
            "내부 추론 과정, 분석 단계, 후보 답변, 선택지 비교, 계획은 출력하지 마세요.\n" +
            "질문에 대한 결론을 먼저 말하고 필요한 설명만 간결하게 작성하세요.\n" +
            "모르는 내용은 추측하지 말고 모른다고 답하세요."
)
