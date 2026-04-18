package com.intellij.ml.llm.template.toolWindow

import com.intellij.ml.llm.template.services.CodeQualityResult
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages

@Service(Service.Level.PROJECT)
class AiAssistantPanel(private val project: Project) {
    fun showResult(result: CodeQualityResult) {
        ApplicationManager.getApplication().invokeLater {
            Messages.showInfoMessage(project, formatResult(result), "AI Code Quality Analysis")
        }
    }

    private fun formatResult(result: CodeQualityResult): String {
        val parts = mutableListOf<String>()

        if (result.score != null) {
            parts += "Score: ${result.score}/100"
        }

        if (result.summary.isNotBlank()) {
            parts += "Summary:\n${result.summary}"
        }

        if (result.issues.isNotEmpty()) {
            val issuesText = result.issues.mapIndexed { index, issue ->
                "${index + 1}. [${issue.severity.ifBlank { "unspecified" }}] ${issue.title}\n" +
                    "Details: ${issue.details}\n" +
                    "Suggestion: ${issue.suggestion}"
            }.joinToString("\n\n")
            parts += "Issues:\n$issuesText"
        }

        if (result.quickWins.isNotEmpty()) {
            val quickWinsText = result.quickWins.mapIndexed { index, item ->
                "${index + 1}. $item"
            }.joinToString("\n")
            parts += "Quick Wins:\n$quickWinsText"
        }

        return parts.joinToString("\n\n").ifBlank { "No structured analysis returned." }
    }
}
