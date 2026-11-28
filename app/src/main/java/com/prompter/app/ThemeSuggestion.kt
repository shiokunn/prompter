package com.prompter.app

/** Raised when the AI returns something that is not a short Japanese theme. */
class ThemeSuggestionException(message: String) : Exception(message)

data class ThemeGeneration(
    val theme: String,
    val loadMillis: Long,
    val generateMillis: Long,
)

/**
 * Prompt and parser shared by the cloud and on-device theme suggestion flows.
 *
 * The suggested theme is deliberately broad (for example 花畑) so the user can
 * build a detailed scene on top of it instead of inventing one from scratch.
 */
object ThemeSuggestionPrompt {
    const val MAX_THEME_LENGTH = 24

    val SYSTEM_PROMPT = """
        You suggest one broad, abstract theme for an anime illustration.
        Reply with exactly one short Japanese noun phrase of 2 to 12 characters,
        for example 花畑, 雨の駅, 夜の森, 海辺, 古い図書館.
        The theme must be a simple idea the user can develop into any scene.
        Never write a full scene, a sentence, an explanation, quotes, Markdown, or English.
        Never name a specific character, copyrighted work, color, or small prop.
    """.trimIndent()

    fun buildUserPrompt(currentTheme: String): String = buildString {
        appendLine("現在のテーマ: ${currentTheme.trim().ifBlank { "（なし）" }}")
        appendLine("抽象的なテーマを1つだけ日本語で返してください。現在のテーマと同じ案は避けてください。")
    }

    fun parse(raw: String): String {
        val firstLine = raw
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() }
            ?: throw ThemeSuggestionException("AIがテーマを返しませんでした。")
        val value = firstLine
            .replace(Regex("(?i)^(テーマ|提案|theme)\\s*[:：]\\s*"), "")
            .trim()
            .trim('`', '"', '\'', '「', '」', '『', '』', '。', '、', '.', '!', '?', '！', '？', '-')
            .trim()
        if (value.isEmpty()) {
            throw ThemeSuggestionException("AIがテーマを返しませんでした。")
        }
        if (value.length > MAX_THEME_LENGTH) {
            throw ThemeSuggestionException("AIが長いテーマを返しました。もう一度お試しください。")
        }
        if (!JAPANESE_REGEX.containsMatchIn(value)) {
            throw ThemeSuggestionException("AIが日本語のテーマを返しませんでした。")
        }
        return value
    }

    private val JAPANESE_REGEX =
        Regex("[\\u3040-\\u30ff\\u3400-\\u4dbf\\u4e00-\\u9fff\\uff66-\\uff9f]")
}
