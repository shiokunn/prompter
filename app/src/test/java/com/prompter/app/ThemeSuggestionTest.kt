package com.prompter.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeSuggestionTest {
    @Test
    fun parsesAShortThemeWithTrailingPunctuation() {
        assertEquals("花畑", ThemeSuggestionPrompt.parse("花畑。"))
    }

    @Test
    fun parsesAThemeWithALabelAndQuote() {
        assertEquals("雨の駅", ThemeSuggestionPrompt.parse("テーマ: 「雨の駅」"))
    }

    @Test
    fun takesOnlyTheFirstNonEmptyLine() {
        assertEquals(
            "夜の森",
            ThemeSuggestionPrompt.parse(
                """
                夜の森
                静かな森に少女が立っています。
                """.trimIndent(),
            ),
        )
    }

    @Test
    fun rejectsAnEmptyResponse() {
        assertThrows(ThemeSuggestionException::class.java) {
            ThemeSuggestionPrompt.parse("  \n ")
        }
    }

    @Test
    fun rejectsAnEnglishResponse() {
        assertThrows(ThemeSuggestionException::class.java) {
            ThemeSuggestionPrompt.parse("flower field")
        }
    }

    @Test
    fun rejectsALongSceneDescription() {
        assertThrows(ThemeSuggestionException::class.java) {
            ThemeSuggestionPrompt.parse("長い黒髪の少女が青いドレスを着て、椅子に座っている")
        }
    }

    @Test
    fun systemPromptAsksForABroadJapaneseNounPhrase() {
        assertTrue(ThemeSuggestionPrompt.SYSTEM_PROMPT.contains("花畑"))
        assertTrue(ThemeSuggestionPrompt.SYSTEM_PROMPT.contains("Never write a full scene"))
    }

    @Test
    fun userPromptCarriesTheCurrentTheme() {
        val prompt = ThemeSuggestionPrompt.buildUserPrompt("花畑")
        assertTrue(prompt.contains("花畑"))
        assertTrue(prompt.contains("避けてください"))
    }
}
