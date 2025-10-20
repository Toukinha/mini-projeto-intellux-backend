package intellux.demo.core.usecase.gpt

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import intellux.demo.core.domain.market.MarketCompetitorsReportEntity
import intellux.demo.core.usecase.UseCase
import intellux.demo.core.usecase.gpt.input.FindCompetitorsInput
import intellux.demo.core.usecase.gpt.output.CompetitorResearchResultOutput
import intellux.demo.core.repository.GPTClientInterface
import intellux.demo.core.repository.MarketReportRepositoryInterface
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class FindCompetitorsUseCase(
  private val gptClient: GPTClientInterface,
  private val mapper: ObjectMapper,
  private val marketReportRepository: MarketReportRepositoryInterface
) : UseCase<FindCompetitorsInput, CompetitorResearchResultOutput> {

  override fun execute(input: FindCompetitorsInput): CompetitorResearchResultOutput {
    val prompt = buildPrompt(input)
    val raw = gptClient.chat(prompt)
    return try {
      val parsed = mapper.readValue<CompetitorResearchResultOutput>(raw)

      marketReportRepository.save(
        MarketCompetitorsReportEntity(
          subject = input.company,
          country = input.country,
          language = input.language,
          maxResults = input.maxResults,
          request = mapper.valueToTree(input),
          result = mapper.valueToTree(parsed)
        )
      )
      parsed
    } catch (_: Exception) {
      val fallback = CompetitorResearchResultOutput(
        company = input.company,
        generatedAt = Instant.now(),
        competitors = emptyList(),
        summary = raw
      )
      marketReportRepository.save(
        MarketCompetitorsReportEntity(
          subject = input.company,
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

  private fun buildPrompt(input: FindCompetitorsInput): String = """
    Você é um pesquisador de mercado. Use **web_search** quando necessário para encontrar concorrentes da empresa abaixo. 
    Regras:
    - Foque em concorrentes **atuais** e **relevantes** no mesmo segmento/ICP.
    - Evite diretórios genéricos e resultados sem fonte confiável.
    - Sempre inclua **pelo menos 2 fontes por concorrente** (URL + título), quando disponíveis.
    - Em caso de informação insuficiente, retorne competitors=[] e **summary** explicando o que faltou.
    - MarketSegment deve ter no max 15 caracteres (<=15 chars)
    - MarketSegment maximo de 3
    
    Contexto:
    - Empresa: ${input.company}
    - Indústria (opcional): ${input.industry ?: "não informada"}
    - País/Região (opcional): ${input.country ?: "não informado"}
    - Máx. concorrentes: ${input.maxResults}
    - Idioma da resposta: ${input.language}
    
    Saída **obrigatória** em **JSON válido** exatamente neste schema:
    {
      "company": "string",
      "generatedAt": "ISO-8601 timestamp",
      "competitors": [
        {
          "name": "string",
          "website": "string|null",
          "marketSegment": "string|null",
          "headquarters": "string|null",
          "similarityScore": 0.0,
          "why": "string",
          "sources": [
            { "url": "string", "title": "string|null", "publishedAt": "string|null" }
          ]
        }
      ],
      "summary": "string"
    }
    
    Preencha "generatedAt" com o timestamp atual. 
    Não inclua texto fora do JSON.
    """.trimIndent()
}