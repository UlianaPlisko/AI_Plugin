package com.intellij.ml.llm.template.actions

import com.intellij.ml.llm.template.services.AiClientService
import com.intellij.ml.llm.template.services.ContextCollectorService
import com.intellij.ml.llm.template.services.PromptBuilderService
import com.intellij.ml.llm.template.services.ResponseParserService
import com.intellij.ml.llm.template.toolWindow.AiAssistantPanel
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiMethod
import com.intellij.psi.util.PsiTreeUtil

class AnalyzeCodeQualityAction : AnAction() {

    override fun update(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR)
        val hasSelection = editor != null && editor.selectionModel.hasSelection()
        e.presentation.isEnabledAndVisible = hasSelection
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return

        // ← NEW: Smart expansion (this is what you asked for)
        expandSelectionIfMostlyInsideElement(project, editor)

        val contextCollector = project.service<ContextCollectorService>()
        val promptBuilder = project.service<PromptBuilderService>()
        val aiClient = project.service<AiClientService>()
        val responseParser = project.service<ResponseParserService>()
        val assistantPanel = project.service<AiAssistantPanel>()

        val context = contextCollector.collectContext(editor) ?: return

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Analyzing code quality...") {
            override fun run(indicator: ProgressIndicator) {
                val prompt = promptBuilder.buildCodeQualityPrompt(
                    context.selectedCode,
                    context.language,
                    context.filename
                )
                val response = aiClient.sendRequest(prompt)
                val choice = response?.choices?.firstOrNull()
                val responseText = choice?.text ?: choice?.message?.content ?: return
                val parsedResult = responseParser.parseResponse(responseText) ?: return
                assistantPanel.showResult(parsedResult)
            }
        })
    }

    /**
     * If the user selected > 80 % of a method or class → expand selection to the FULL element.
     * This makes ContextCollectorService receive the complete function/class automatically.
     */
    private fun expandSelectionIfMostlyInsideElement(project: Project, editor: Editor) {
        val psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.document) ?: return
        val selectionModel = editor.selectionModel
        if (!selectionModel.hasSelection()) return

        val start = selectionModel.selectionStart
        val end = selectionModel.selectionEnd

        val elementAtStart = psiFile.findElementAt(start) ?: return

        // 1. Check method first
        val method = PsiTreeUtil.getParentOfType(elementAtStart, PsiMethod::class.java, false)
        if (method != null && isMostlySelected(method, start, end)) {
            val range = method.textRange
            selectionModel.setSelection(range.startOffset, range.endOffset)
            return
        }

        // 2. Check class
        val clazz = PsiTreeUtil.getParentOfType(elementAtStart, PsiClass::class.java, false)
        if (clazz != null && isMostlySelected(clazz, start, end)) {
            val range = clazz.textRange
            selectionModel.setSelection(range.startOffset, range.endOffset)
        }
    }

    private fun isMostlySelected(element: PsiElement, selectionStart: Int, selectionEnd: Int): Boolean {
        val range = element.textRange ?: return false
        val elemStart = range.startOffset
        val elemEnd = range.endOffset

        val overlapStart = maxOf(selectionStart, elemStart)
        val overlapEnd = minOf(selectionEnd, elemEnd)
        if (overlapStart >= overlapEnd) return false

        val overlapLength = overlapEnd - overlapStart
        val elementLength = elemEnd - elemStart
        if (elementLength == 0) return false

        return (overlapLength.toDouble() / elementLength) > 0.8
    }
}