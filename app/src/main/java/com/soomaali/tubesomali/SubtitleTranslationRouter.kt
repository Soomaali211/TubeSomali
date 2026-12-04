package com.soomaali.tubesomali

/**
 * Routes subtitle text through the translation stages supported by TubeSomali.
 *
 * This class decides the route only. It does not perform language detection or
 * translation; those are supplied by separate model-backed components.
 */
enum class SubtitleTranslationRoute {
    ALREADY_SOMALI,
    ENGLISH_TO_SOMALI,
    SOURCE_TO_ENGLISH_THEN_SOMALI,
    NEEDS_LANGUAGE_CONFIRMATION
}

object SubtitleTranslationRouter {
    const val DEFAULT_CONFIDENCE_THRESHOLD = 0.75

    fun route(
        languageCode: String?,
        confidence: Double = 1.0,
        confidenceThreshold: Double = DEFAULT_CONFIDENCE_THRESHOLD
    ): SubtitleTranslationRoute {
        val normalized = languageCode
            ?.trim()
            ?.lowercase()
            ?.replace('_', '-')
            ?.substringBefore('-')
            ?.takeIf { it.isNotBlank() && it != "und" }

        if (normalized == null || confidence < confidenceThreshold) {
            return SubtitleTranslationRoute.NEEDS_LANGUAGE_CONFIRMATION
        }

        return when (normalized) {
            "so" -> SubtitleTranslationRoute.ALREADY_SOMALI
            "en" -> SubtitleTranslationRoute.ENGLISH_TO_SOMALI
            else -> SubtitleTranslationRoute.SOURCE_TO_ENGLISH_THEN_SOMALI
        }
    }
}
