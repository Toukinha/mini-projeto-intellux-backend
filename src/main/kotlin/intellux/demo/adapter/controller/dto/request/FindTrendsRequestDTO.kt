package intellux.demo.adapter.controller.dto.request

data class FindTrendsRequestDTO(
  val topic: String,
  val timeframe: String? = null,
  val language: String? = null
)
