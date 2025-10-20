package intellux.demo.infra

import intellux.demo.core.repository.GPTClientInterface
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpStatusCodeException
import org.springframework.web.client.RestTemplate

@Service
class GPTClient(
  private val restTemplate: RestTemplate
) : GPTClientInterface {

  @Value("\${openai.api.key}")
  private lateinit var apiKey: String
  @Value("\${openai.api.url:https://api.openai.com/v1/responses}")
  private lateinit var url: String

  override fun chat(prompt: String): String {
    val headers = HttpHeaders().apply {
      contentType = MediaType.APPLICATION_JSON
      set("Authorization", "Bearer $apiKey")
      set("Accept", "application/json")
    }

    val body = mapOf(
      "model" to "gpt-5-mini",
      "input" to prompt,
      "tools" to listOf(mapOf("type" to "web_search")),
      "tool_choice" to "auto",
    )

    return try {
      val res = restTemplate.postForEntity(url, HttpEntity(body, headers), Map::class.java)
      val payload = res.body ?: return "Sem resposta da API."

      (payload["output_text"] as? String)
        ?: run {
          @Suppress("UNCHECKED_CAST")
          val output = payload["output"] as? List<Map<String, Any?>>
          val msg = output?.firstOrNull { it["type"] == "message" }
          val content = msg?.get("content") as? List<Map<String, Any?>>
          content?.firstOrNull { it["type"] == "output_text" }?.get("text") as? String
        }
        ?: "Resposta vazia."
    } catch (e: HttpStatusCodeException) {
      val status = e.statusCode.value()
      val reqId = e.responseHeaders?.getFirst("x-request-id")
      val raw = e.responseBodyAsString
      "Erro da OpenAI: OpenAI $status (req_id=$reqId) body=$raw"
    }
  }
}
