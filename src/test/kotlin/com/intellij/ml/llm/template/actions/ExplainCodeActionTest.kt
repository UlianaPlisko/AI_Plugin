package com.intellij.ml.llm.template.actions

import com.intellij.ml.llm.template.models.sendChatRequest
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.Presentation
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.util.registry.Registry
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ml.llm.template.models.openai.OpenAiChatMessage
import com.intellij.testFramework.TestActionEvent

class ExplainCodeActionTest : BasePlatformTestCase() {
    fun testActionIsAvailable() {
        val action = ExplainCodeAction()
        myFixture.configureByText("Test.kt", "fun main() { <caret> }")
        
        val event = createEvent(action)
        action.update(event)
        
        assertTrue(event.presentation.isEnabledAndVisible)
    }

    fun testMockRequestMechanism() {
        // Enable mock requests
        Registry.get("llm.for.code.enable.mock.requests").setValue(true)
        
        try {
            val messages = listOf(
                OpenAiChatMessage("user", "Hello")
            )
            val response = sendChatRequest(project, messages)
            assertNotNull(response)
            assertEquals("hello world from mock chat gpt", response?.getSuggestions()?.firstOrNull()?.text)
        } finally {
            Registry.get("llm.for.code.enable.mock.requests").setValue(false)
        }
    }

    private fun createEvent(action: ExplainCodeAction): AnActionEvent {
        val dataContext = SimpleDataContext.builder()
            .add(CommonDataKeys.PROJECT, project)
            .add(CommonDataKeys.EDITOR, myFixture.editor)
            .add(CommonDataKeys.PSI_FILE, myFixture.file)
            .build()
        
        return AnActionEvent.createFromAnAction(action, null, "unknown", dataContext)
    }
}
