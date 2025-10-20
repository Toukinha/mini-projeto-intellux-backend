package intellux.demo.core.usecase.gpt

import com.fasterxml.jackson.databind.ObjectMapper
import intellux.demo.core.domain.market.MarketTrendsReportEntity
import intellux.demo.core.usecase.UseCase
import intellux.demo.core.usecase.gpt.input.FindTrendsInput
import intellux.demo.core.usecase.gpt.output.TrendsResearchResultOutput
import intellux.demo.core.repository.GPTClientInterface
import intellux.demo.core.repository.MarketReportRepositoryInterface
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class FindTrendsUseCase(
  private val gptClient: GPTClientInterface,
  private val mapper: ObjectMapper,
  private val marketReportRepository: MarketReportRepositoryInterface
) : UseCase<FindTrendsInput, TrendsResearchResultOutput> {

  override fun execute(input: FindTrendsInput): TrendsResearchResultOutput {
    val raw = gptClient.chat(buildPrompt(input))
    return try {
      val parsed = mapper.readValue(raw, TrendsResearchResultOutput::class.java)
      marketReportRepository.save(
        MarketTrendsReportEntity(
          subject = input.topic,
          timeframe = input.timeframe,
          country = input.country,
          language = input.language,
          maxResults = input.maxResults,
          request = mapper.valueToTree(input),
          result = mapper.valueToTree(parsed)
        )
      )
      parsed
    } catch (_: Exception) {
      val fallback = TrendsResearchResultOutput(
        topic = input.topic,
        generatedAt = Instant.now(),
        trends = emptyList(),
        summary = raw.ifBlank { "Falha ao estruturar a resposta." }
      )
      marketReportRepository.save(
        MarketTrendsReportEntity(
          subject = input.topic,
          timeframe = input.timeframe,
          country = input.country,
          language = input.language,
          maxResults = input.maxResults,
          request = mapper.valueToTree(input),
          result = mapper.valueToTree(fallback)
        )
      )
      fallback
    }
  }

  private fun buildPrompt(input: FindTrendsInput): String = """
  Você é um pesquisador de mercado. Use **web_search** quando necessário para encontrar **tendências** ligadas ao tópico.

  Regras de concisão e robustez:
  - Sempre produza **pelo menos 1** tendência (best-effort). Se a evidência for fraca, marque relevanceScore ≤ 0.3 e explique em "description".
  - **Timeframe é preferencial (soft)**: priorize "${input.timeframe ?: "não informado"}", mas se não houver evidência suficiente, expanda gradualmente (p.ex., 30d → 90d → YTD) e **marque** a data em "publishedAt".
  - **Fontes**: até **2** por tendência; **1 fonte já é suficiente** se as demais forem fracas. Se não houver fonte confiável, retorne sources=[] e explique na "description".
  - Evite conteúdo raso e duplicado. Seja **curto**: "description" ≤ 300 caracteres.
  - **Máx. tendências**: ${input.maxResults}. Idioma: ${input.language}.

  Contexto:
  - Tópico: ${input.topic}
  - País/Região (opcional): ${input.country ?: "não informado"}

  Saída **obrigatória** em **JSON válido** exatamente neste schema:
  {
    "topic": "string",
    "generatedAt": "ISO-8601 timestamp",
    "trends": [
      {
        "name": "string",
        "description": "string (<=300 chars)",
        "relevanceScore": 0.0,
        "sources": [
          { "url": "string", "title": "string|null", "publishedAt": "string|null" }
        ]
      }
    ],
    "summary": "string (<=2 frases)"
  }

  Preencha "generatedAt" com o timestamp atual.
  Não inclua texto fora do JSON.
""".trimIndent()

}