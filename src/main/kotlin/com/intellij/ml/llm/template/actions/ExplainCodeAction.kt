package com.intellij.ml.llm.template.actions

import com.intellij.ml.llm.template.models.openai.OpenAiChatMessage
import com.intellij.ml.llm.template.models.sendChatRequest
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.ui.Messages
import com.intellij.icons.AllIcons

class ExplainCodeAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val selectedText = editor.selectionModel.selectedText ?: editor.document.text

        val task = object : Task.Backgroundable(project, "Explaining Code") {
            override fun run(indicator: ProgressIndicator) {
                val messages = listOf(
                    OpenAiChatMessage("system", "You are a helpful assistant that explains code."),
                    OpenAiChatMessage("user", "Explain this code:\n\n$selectedText")
                )
                val response = sendChatRequest(project, messages)
                val explanation = response?.getSuggestions()?.firstOrNull()?.text

                com.intellij.openapi.application.invokeLater {
                    Messages.showInfoMessage(project, explanation ?: "Failed to get explanation", "Code Explanation")
                }
            }
        }
        ProgressManager.getInstance().run(task)
    }

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null && e.getData(CommonDataKeys.EDITOR) != null
    }
}