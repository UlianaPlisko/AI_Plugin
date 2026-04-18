package com.intellij.ml.llm.template.actions

import com.intellij.ml.llm.template.intentions.ApplyTransformationIntention
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project

class SuggestRefactorAction : ApplyTransformationIntention() {
    override fun getInstruction(project: Project, editor: Editor): String {
        return "Refactor this code to improve readability and maintainability."
    }

    override fun getText(): String = "Suggest Refactoring"
}