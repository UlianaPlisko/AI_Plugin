package com.intellij.ml.llm.template.services

import com.intellij.openapi.components.Service

@Service(Service.Level.PROJECT)
class PromptBuilderService {
    fun buildCodeQualityPrompt(selectedCode: String, language: String, filename: String): String {
        return """
            Analyze the following $language code from file "$filename" for code quality.
            Focus on readability, maintainability, correctness risks, and potential performance issues.
            
            Return ONLY valid JSON (no markdown, no explanations around it) in this shape:
            {
              "score": 0..100,
              "summary": "short summary",
              "issues": [
                {
                  "severity": "high|medium|low",
                  "title": "issue title",
                  "details": "why this matters",
                  "suggestion": "concrete fix"
                }
              ],
              "quickWins": ["short actionable improvement"]
            }
            
            Code:
            ```$language
            $selectedCode
            ```
        """.trimIndent()
    }
}
