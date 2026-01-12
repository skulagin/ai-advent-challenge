package com.example

import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable
import java.io.*
import java.net.*
import java.net.http.*
import java.net.URI
import kotlin.concurrent.thread

@Serializable
data class OpenRouterResponse(
    val choices: List<Choice>? = null,
    val error: OpenRouterError? = null
)

@Serializable
data class OpenRouterError(
    val message: String? = null,
    val code: Int? = null,
    val metadata: Map<String, String>? = null // This often contains the real provider error
)

@Serializable
data class Choice(val message: Message)

@Serializable
data class Message(val content: String)


fun main() {
    val port = 5001
    val password = "yourpassword123"
    val apiKey = System.getenv("OPENROUTER_API_KEY") ?: throw Exception("API Key missing")

    val server = ServerSocket(port)
    println("Kotlin AI Server started on port $port")

    while (true) {
        val client = server.accept()
        thread { handleClient(client, password, apiKey) }
    }
}

fun handleClient(client: Socket, pass: String, apiKey: String) {
    val reader = BufferedReader(InputStreamReader(client.getInputStream()))
    val writer = PrintWriter(client.getOutputStream(), true)

    writer.println("Connection established. Enter Password:")
    val authAttempt = reader.readLine()?.trim()

    if (authAttempt != pass) {
        writer.println("Access Denied.")
        client.close()
        return
    }

    writer.println("Authenticated. Commands: /start, /stop, /exit")
    writer.print("> ")
    writer.flush()

    var isActive = false
    val httpClient = HttpClient.newHttpClient()

    while (true) {
        val input = reader.readLine()?.trim() ?: break

        when (input) {
            "/exit" -> {
                writer.println("Goodbye.")
                break
            }
            "/start" -> {
                isActive = true
                writer.println("AI Session Started. Send your prompts.")
            }
            "/stop" -> {
                isActive = false
                writer.println("AI Session Stopped.")
            }
            else -> {
                if (isActive) {
                    writer.println("Thinking...")
                    val response = callOpenRouter(httpClient, apiKey, input)
                    writer.println("\n$response\n")
                } else {
                    writer.println("System idle. Use /start to chat.")
                }
            }
        }
        writer.print("> ")
        writer.flush()
    }
    client.close()
}

val jsonParser = Json { ignoreUnknownKeys = true }

fun callOpenRouter(client: HttpClient, apiKey: String, prompt: String): String {
    val escapedPrompt = prompt.replace("\"", "\\\"").replace("\n", "\\n")

    // 1. Try a different stable model if Gemini Flash Exp is failing
    val modelId = "google/gemini-2.0-flash-001"

    val jsonBody = """
        {
            "model": "$modelId",
            "messages": [{"role": "user", "content": "$escapedPrompt"}]
        }
    """.trimIndent()

    val request = HttpRequest.newBuilder()
        .uri(URI.create("https://openrouter.ai/api/v1/chat/completions"))
        .header("Authorization", "Bearer $apiKey")
        .header("Content-Type", "application/json")
        // 2. OpenRouter likes these headers to identify the app
        .header("HTTP-Referer", "http://localhost")
        .header("X-Title", "Kotlin-CLI-Bot")
        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
        .build()

    return try {
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        val body = response.body()

        // Debug: Print raw body to VPS console so you can see exactly what the provider says
        println("RAW RESPONSE: $body")

        val data = jsonParser.decodeFromString<OpenRouterResponse>(body)

        when {
            !data.choices.isNullOrEmpty() -> {
                data.choices.first().message.content
            }
            data.error != null -> {
                "API Error: ${data.error.message} (Code: ${data.error.code})"
            }
            else -> "Unknown error structure. Check VPS console for RAW RESPONSE."
        }
    } catch (e: Exception) {
        "Parsing Error: ${e.message}"
    }
}