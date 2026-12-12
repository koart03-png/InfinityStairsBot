package com.infinitystairs.bot

import android.media.Image

/**
 * Заготовка анализатора.
 *
 * Следующий этап: получить реальные кадры и размеченные примеры правильного
 * действия (TURN / CLIMB). Не подменяем неизвестное правило случайной эвристикой.
 */
enum class StairAction { TURN, CLIMB }

data class VisionDecision(
    val action: StairAction?,
    val confidence: Float,
    val reason: String
)

class StairVisionAnalyzer {
    fun analyze(image: Image): VisionDecision {
        return VisionDecision(
            action = null,
            confidence = 0f,
            reason = "Нет откалиброванного правила распознавания; автокасания запрещены."
        )
    }
}
