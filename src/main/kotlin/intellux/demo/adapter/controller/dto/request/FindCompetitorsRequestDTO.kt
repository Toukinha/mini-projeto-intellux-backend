package intellux.demo.adapter.controller.dto.request

data class FindCompetitorsRequestDTO(
  val company: String,
  val industry: String? = null,
  val language: String? = null,
)
