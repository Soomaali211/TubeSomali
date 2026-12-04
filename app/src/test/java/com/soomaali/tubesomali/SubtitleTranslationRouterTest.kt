package com.soomaali.tubesomali

import org.junit.Assert.assertEquals
import org.junit.Test

class SubtitleTranslationRouterTest {
    @Test
    fun englishUsesSelectedOpusEnglishToSomaliModel() {
        assertEquals(
            SubtitleTranslationRoute.ENGLISH_TO_SOMALI,
            SubtitleTranslationRouter.route("en")
        )
    }

    @Test
    fun englishRegionalCodeUsesDirectRoute() {
        assertEquals(
            SubtitleTranslationRoute.ENGLISH_TO_SOMALI,
            SubtitleTranslationRouter.route("en-US")
        )
    }

    @Test
    fun nonEnglishLanguageMustFirstBeConvertedToEnglish() {
        listOf("ar", "tr", "fr", "hi", "zh").forEach { language ->
            assertEquals(
                SubtitleTranslationRoute.SOURCE_TO_ENGLISH_THEN_SOMALI,
                SubtitleTranslationRouter.route(language)
            )
        }
    }

    @Test
    fun somaliCaptionsAreNotTranslatedAgain() {
        assertEquals(
            SubtitleTranslationRoute.ALREADY_SOMALI,
            SubtitleTranslationRouter.route("so")
        )
    }

    @Test
    fun uncertainDetectionRequiresConfirmation() {
        assertEquals(
            SubtitleTranslationRoute.NEEDS_LANGUAGE_CONFIRMATION,
            SubtitleTranslationRouter.route("en", confidence = 0.42)
        )
        assertEquals(
            SubtitleTranslationRoute.NEEDS_LANGUAGE_CONFIRMATION,
            SubtitleTranslationRouter.route(null)
        )
    }
}
