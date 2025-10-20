package intellux.demo.adapter.controller

import intellux.demo.adapter.controller.dto.request.FindCompetitorsRequestDTO
import intellux.demo.adapter.controller.dto.request.FindTrendsRequestDTO
import intellux.demo.adapter.controller.dto.response.ReportListItemResponseDTO
import intellux.demo.core.domain.market.ReportType
import intellux.demo.core.domain.market.SortDir
import intellux.demo.core.repository.MarketReportRepositoryInterface
import intellux.demo.core.usecase.gpt.FindCompetitorsUseCase
import intellux.demo.core.usecase.gpt.FindTrendsUseCase
import intellux.demo.core.usecase.gpt.input.FindCompetitorsInput
import intellux.demo.core.usecase.gpt.input.FindTrendsInput
import intellux.demo.core.usecase.gpt.output.CompetitorResearchResultOutput
import intellux.demo.core.usecase.gpt.output.TrendsResearchResultOutput
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@CrossOrigin(
  origins = ["http://localhost:3000", "http://127.0.0.1:3000"],
  allowedHeaders = ["Content-Type","Authorization","Accept","X-Requested-With"],
  exposedHeaders = ["x-request-id"],
  methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS, RequestMethod.PUT, RequestMethod.DELETE]
)
@RestController
@RequestMapping("/market")
class MarketController(
  private val findCompetitorsUseCase: FindCompetitorsUseCase,
  private val findTrendsUseCase: FindTrendsUseCase,
  private val repo: MarketReportRepositoryInterface
) {
  @PostMapping("/competitors")
  @ResponseStatus(HttpStatus.CREATED)
  fun find(
    @RequestParam country: String? = null,
    @RequestParam maxResults: String? = null,
    @RequestBody request: FindCompetitorsRequestDTO
  ): CompetitorResearchResultOutput {
    val result = maxResults?.toIntOrNull() ?: 1
    val input = FindCompetitorsInput(
      company = request.company,
      industry = request.industry,
      country = country,
      maxResults = result,
      language = request.language
    )
    return findCompetitorsUseCase.execute(input)
  }

  @PostMapping("/trends")
  @ResponseStatus(HttpStatus.CREATED)
  fun find(
    @RequestParam country: String? = null,
    @RequestParam maxResults: String? = null,
    @RequestBody request: FindTrendsRequestDTO
  ): TrendsResearchResultOutput {
    val result = maxResults?.toIntOrNull() ?: 1
    val input = FindTrendsInput(
      topic = request.topic,
      timeframe = request.timeframe,
      country = country,
      maxResults = result,
      language = request.language
    )
    return findTrendsUseCase.execute(input)
  }

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  fun list(
    @RequestParam(required = false) type: ReportType?,
    @RequestParam(required = false) subject: String?,
    @RequestParam(required = false) country: String?,
    @RequestParam(required = false) language: String?,
    @RequestParam(required = false, defaultValue = "desc") order: String
  ): List<ReportListItemResponseDTO> {
    val sortDir = if (order.equals("asc", ignoreCase = true)) SortDir.ASC else SortDir.DESC

    return repo.findAll(
      type = type,
      subject = subject,
      country = country,
      language = language,
      sortDir = sortDir
    ).map { r ->
      ReportListItemResponseDTO(
        id = r.id,
        type = r.type,
        subject = r.subject,
        createdAt = r.createdAt,
        result = r.result
      )
    }
  }
}
