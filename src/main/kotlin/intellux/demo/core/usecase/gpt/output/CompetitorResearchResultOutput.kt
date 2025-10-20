package intellux.demo.core.usecase.gpt.output

import intellux.demo.core.usecase.gpt.input.Competitor
import java.time.Instant

data class CompetitorResearchResultOutput(
  val company: String,
  val generatedAt: Instant,
  val competitors: List<Competitor>,
  val summary: String
)