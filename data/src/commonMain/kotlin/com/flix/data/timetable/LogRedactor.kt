package com.flix.data.timetable

internal class LogRedactor(private val apiKey: String) {
    fun redact(text: String?): String {
        val withoutParameter = text
            .orEmpty()
            .replace(regex = apiKeyParameter, replacement = "$1$MASK")
        return if (apiKey.isEmpty()) withoutParameter else withoutParameter.replace(oldValue = apiKey, newValue = MASK)
    }

    private companion object {
        const val MASK = "***"
        val apiKeyParameter = Regex(pattern = "(apiKey=)[^&,\\s\\]\">]*", option = RegexOption.IGNORE_CASE)
    }
}
