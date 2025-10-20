package intellux.demo.core.domain.market

import com.fasterxml.jackson.databind.JsonNode
import jakarta.persistence.Column
import jakarta.persistence.DiscriminatorValue
import jakarta.persistence.Entity

@Entity
@DiscriminatorValue("TRENDS")
class MarketTrendsReportEntity(
  subject: String,
  country: String? = null,
  language: String? = null,
  maxResults: Int? = null,
  request: JsonNode? = null,
  result: JsonNode,

  @Column(name = "time_frame")
  var timeframe: String? = null,

) : MarketReportEntity(
  subject = subject,
  country = country,
  language = language,
  maxResults = maxResults,
  result = result,
  request = request
)