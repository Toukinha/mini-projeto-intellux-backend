package intellux.demo.core.usecase.gpt.input


data class FindCompetitorsInput(
  val company: String,
  val industry: String? = null,
  val country: String? = null,
  val maxResults: Int  = 1,
  val language: String? = null
)

data class Source(
  val url: String,
  val title: String? = null,
  val publishedAt: String? = null
)

data class Competitor(
  val name: String,
  val website: String? = null,
  val marketSegment: String? = null,
  val headquarters: String? = null,
  val similarityScore: Double,
  val why: String,
  val sources: List<Source>
)