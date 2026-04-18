package com.intellij.ml.llm.template.services

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.intellij.openapi.components.Service

@Service(Service.Level.PROJECT)
class ResponseParserService {
    private val gson = Gson()

    fun parseResponse(responseText: String): CodeQualityResult? {
        val normalizedText = responseText.trim()
        if (normalizedText.isEmpty()) return null

        val jsonBlock = extractJson(normalizedText)
        if (jsonBlock == null) {
            return CodeQualityResult(
                score = null,
                summary = normalizedText,
                issues = emptyList(),
                quickWins = emptyList(),
            )
        }

        return runCatching {
            val payload = gson.fromJson(jsonBlock, ParsedPayload::class.java)
            CodeQualityResult(
                score = payload.score,
                summary = payload.summary?.trim().orEmpty(),
                issues = payload.issues.orEmpty().map {
                    ParsedIssue(
                        severity = it.severity?.trim().orEmpty(),
                        title = it.title?.trim().orEmpty(),
                        details = it.details?.trim().orEmpty(),
                        suggestion = it.suggestion?.trim().orEmpty(),
                    )
                }.filter { it.title.isNotEmpty() || it.details.isNotEmpty() || it.suggestion.isNotEmpty() },
                quickWins = payload.quickWins.orEmpty().map { it.trim() }.filter { it.isNotEmpty() },
            )
        }.getOrNull()
    }

    private fun extractJson(text: String): String? {
        if (text.startsWith("{") && text.endsWith("}")) {
            return text
        }

        val blockRegex = Regex("```(?:json)?\\s*(\\{[\\s\\S]*})\\s*```", RegexOption.IGNORE_CASE)
        val blockMatch = blockRegex.find(text)?.groupValues?.getOrNull(1)
        if (blockMatch != null) return blockMatch

        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start == -1 || end <= start) return null
        val candidate = text.substring(start, end + 1)
        return runCatching {
            JsonParser.parseString(candidate)
            candidate
        }.getOrNull()
    }
}

data class CodeQualityResult(
    val score: Int?,
    val summary: String,
    val issues: List<ParsedIssue>,
    val quickWins: List<String>,
)

data class ParsedIssue(
    val severity: String,
    val title: String,
    val details: String,
    val suggestion: String,
)

private data class ParsedPayload(
    val score: Int? = null,
    val summary: String? = null,
    val issues: List<ParsedIssuePayload>? = null,
    val quickWins: List<String>? = null,
)

private data class ParsedIssuePayload(
    val severity: String? = null,
    val title: String? = null,
    val details: String? = null,
    val suggestion: String? = null,
)
