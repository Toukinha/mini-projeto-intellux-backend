package intellux.demo.core.usecase.gpt.output

import java.time.Instant

data class TrendsResearchResultOutput(
  val topic: String,
  val generatedAt: Instant,
  val trends: List<TrendInsightDTO>,
  val summary: String
)
