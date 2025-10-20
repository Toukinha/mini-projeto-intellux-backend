package intellux.demo.adapter.controller.dto.response

import com.fasterxml.jackson.databind.JsonNode
import intellux.demo.core.domain.market.ReportType
import java.time.LocalDateTime
import java.util.*

data class ReportListItemResponseDTO(
  val id: UUID,
  val type: ReportType?,
  val subject: String,
  val createdAt: LocalDateTime,
  val result: JsonNode
)
