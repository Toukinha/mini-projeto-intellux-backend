package intellux.demo.core.usecase.gpt.input

data class FindTrendsInput(
  val topic: String,
  val timeframe: String? = null,
  val country: String? = null,
  val maxResults: Int = 1,
  val language: String? = "pt-BR"
)
