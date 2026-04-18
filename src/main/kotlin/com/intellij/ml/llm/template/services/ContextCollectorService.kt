package com.intellij.ml.llm.template.services

import com.intellij.openapi.components.Service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager

@Service(Service.Level.PROJECT)
class ContextCollectorService(private val project: Project) {

    data class AnalysisContext(
        val selectedCode: String,
        val language: String,
        val filename: String,
    )

    fun collectContext(editor: Editor): AnalysisContext? {
        val selectedCode = editor.selectionModel.selectedText?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.document)

        return AnalysisContext(
            selectedCode = selectedCode,
            language = psiFile?.language?.displayName ?: "Unknown",
            filename = psiFile?.name ?: "Unknown",
        )
    }
}
