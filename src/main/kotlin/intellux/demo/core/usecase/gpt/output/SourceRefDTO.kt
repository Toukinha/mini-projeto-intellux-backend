package intellux.demo.core.usecase.gpt.output

data class SourceRefDTO(
  val url: String,
  val title: String? = null,
  val publishedAt: String? = null
)