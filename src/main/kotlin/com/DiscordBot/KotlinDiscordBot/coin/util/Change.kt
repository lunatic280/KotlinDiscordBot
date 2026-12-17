package com.DiscordBot.KotlinDiscordBot.coin.util

/**
 * 빗썸 등락 방향을 Discord 임베드의 색상과 한글 라벨에 연결한다.
 * [fromApi]는 대소문자를 구분하지 않으며 누락되거나 모르는 코드는 [EVEN]으로 표시한다.
 */
enum class Change(
    val code: String,
    val color: Int,
    val emoji: String,
    val ko: String,
    val arrow: String
) {
    RISE(
        code = "RISE",
        color = 0xE74C3C,      // 빨강
        emoji = "🔴",
        ko = "상승",
        arrow = "▲"
    ),
    FALL(
        code = "FALL",
        color = 0x3498DB,      // 파랑
        emoji = "🔵",
        ko = "하락",
        arrow = "▼"
    ),
    EVEN(
        code = "EVEN",
        color = 0x000000,          // 무색
        emoji = "⚪",
        ko = "보합",
        arrow = "—"
    );

    companion object {
        // API의 change 문자열을 내부 Change enum 값으로 변환하는 함수입니다.
        fun fromApi(value: String?): Change =
            entries.firstOrNull { it.code.equals(value, ignoreCase = true) } ?: EVEN
    }

    /**
     * 변화 방향과 퍼센트 값을 Discord 메시지에 표시할 라벨로 만드는 함수입니다.
     * 예) "🔴 ▲ 상승 (+1.23%)"
     */
    fun labelWithPct(pct: Double?): String {
        // 등락률을 계산할 수 없을 때는 부호 없는 0.00%를 표시한다.
        val pctLabel = pct?.let { formatSignedPct(it) } ?: "0.00%"
        return "$emoji $arrow $ko ($pctLabel)"
    }
}

// 퍼센트 값을 양수 부호가 포함된 문자열로 포맷하는 함수입니다.
private fun formatSignedPct(pct: Double): String {
    val sign = if (pct >= 0.0) "+" else ""
    return "%s%.2f%%".format(sign, pct)
}
