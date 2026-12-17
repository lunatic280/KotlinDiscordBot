package com.DiscordBot.KotlinDiscordBot.gemma.service

/**
 * 한 모델을 호출한 시점부터 성공 또는 실패를 관찰할 때까지의 시간(밀리초)을 기록한다.
 *
 * @property httpAndBodyMs 응답 본문 전체를 문자열로 받기까지의 시간. 본문을 받기 전에 실패하면 0이다.
 * @property responseJsonParseMs JSON 변환을 완료한 경우에만 기록하며 그 외에는 0이다.
 * @property succeeded 모델 호출 단계의 성공 여부. 이후 답변 추출과 Discord 전송은 별도 단계다.
 * @property statusCode HTTP 응답 예외에서 얻은 상태 코드. 성공했거나 상태 코드를 알 수 없으면 `null`이다.
 */
data class GemmaModelCallTiming(
    val model: String,
    val httpAndBodyMs: Double,
    val responseJsonParseMs: Double,
    val elapsedMs: Double,
    val succeeded: Boolean,
    val statusCode: Int? = null,
)

/**
 * 한 질문의 요청 준비부터 답변 추출까지 측정한 시간(밀리초)을 묶는다.
 *
 * @property modelCalls 모델을 시도한 순서대로 기록하며 대체 모델을 썼다면 첫 호출의 실패도 포함한다.
 * @property serviceTotalMs Discord 응답 유예와 임베드 작성·전송을 제외한 서비스 전체 시간
 */
data class GemmaTiming(
    val requestBuildMs: Double,
    val requestJsonSerializeMs: Double,
    val modelCalls: List<GemmaModelCallTiming>,
    val responseExtractMs: Double,
    val serviceTotalMs: Double,
)

/** 명령에 전달하는 서비스 결과. [answer]에는 모델 답변을 추출하지 못했을 때의 안내 문구도 들어갈 수 있다. */
data class GemmaResult(
    val answer: String,
    val timing: GemmaTiming,
)
