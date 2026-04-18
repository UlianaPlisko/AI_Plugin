package com.intellij.ml.llm.template.services

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intellij.ml.llm.template.LLMBundle
import com.intellij.ml.llm.template.models.openai.OpenAiChatMessage
import com.intellij.ml.llm.template.settings.LLMSettingsManager
import com.intellij.ml.llm.template.showAuthorizationFailedNotification
import com.intellij.ml.llm.template.showRequestFailedNotification
import com.intellij.ml.llm.template.showUnauthorizedNotification
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.util.io.HttpRequests
import java.io.IOException
import java.net.HttpURLConnection

@Service(Service.Level.PROJECT)
class AiClientService(private val project: Project) {
    private val gson = Gson()

    fun sendRequest(prompt: String): OpenAiChatResponse? {
        val apiKey = LLMSettingsManager.getInstance().getOpenAiKey().ifBlank { null }
        if (apiKey == null) {
            showUnauthorizedNotification(project)
            return null
        }

        val settings = LLMSettingsManager.getInstance()
        val body = ChatCompletionRequestBody(
            model = DEFAULT_MODEL,
            messages = listOf(
                OpenAiChatMessage(
                    role = "system",
                    content = "You are a senior code reviewer. Return structured, concise and practical results."
                ),
                OpenAiChatMessage(role = "user", content = prompt),
            ),
            temperature = settings.getTemperature(),
            topP = settings.getTopP(),
            numberOfSuggestions = 1,
            maxTokens = maxOf(256, settings.getMaxTokens())
        )

        return try {
            HttpRequests.post(CHAT_COMPLETIONS_URL, "application/json")
                .tuner { connection ->
                    connection.setRequestProperty("Authorization", "Bearer $apiKey")
                    val organization = LLMSettingsManager.getInstance().getOpenAiOrganization().ifBlank { null }
                    if (organization != null) {
                        connection.setRequestProperty("OpenAI-Organization", organization)
                    }
                }
                .connect { request ->
                    request.write(gson.toJson(body))

                    val responseCode = (request.connection as HttpURLConnection).responseCode
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        gson.fromJson(request.readString(), OpenAiChatResponse::class.java)
                    } else {
                        null
                    }
                }
        } catch (e: HttpRequests.HttpStatusException) {
            when (e.statusCode) {
                HttpURLConnection.HTTP_UNAUTHORIZED -> showAuthorizationFailedNotification(project)
                else -> showRequestFailedNotification(
                    project,
                    LLMBundle.message("notification.request.failed.message", e.message ?: "")
                )
            }
            logger.warn(e)
            null
        } catch (e: IOException) {
            showRequestFailedNotification(
                project,
                LLMBundle.message("notification.request.failed.message", e.message ?: "")
            )
            logger.warn(e)
            null
        }
    }

    companion object {
        private val logger = Logger.getInstance(AiClientService::class.java)
        private const val CHAT_COMPLETIONS_URL = "https://api.openai.com/v1/chat/completions"
        private const val DEFAULT_MODEL = "gpt-4o-mini"
    }
}

data class OpenAiChatResponse(
    val choices: List<ChatChoice> = emptyList(),
)

data class ChatChoice(
    val text: String? = null,
    val message: ChoiceMessage? = null,
)

data class ChoiceMessage(
    val content: String? = null,
)

private data class ChatCompletionRequestBody(
    val model: String,
    val messages: List<OpenAiChatMessage>,
    val temperature: Double? = null,
    @SerializedName("top_p")
    val topP: Double? = null,
    @SerializedName("n")
    val numberOfSuggestions: Int? = null,
    @SerializedName("max_tokens")
    val maxTokens: Int? = null,
)
