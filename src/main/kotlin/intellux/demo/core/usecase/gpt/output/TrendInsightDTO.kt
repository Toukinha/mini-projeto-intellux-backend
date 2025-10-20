package intellux.demo.core.usecase.gpt.output

data class TrendInsightDTO(
  val name: String,
  val description: String,
  val relevanceScore: Double,
  val sources: List<SourceRefDTO> = emptyList()
)
