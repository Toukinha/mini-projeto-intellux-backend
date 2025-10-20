package intellux.demo.core.repository

import intellux.demo.core.domain.market.MarketReportEntity
import intellux.demo.core.domain.market.ReportType
import intellux.demo.core.domain.market.SortDir

interface MarketReportRepositoryInterface {
  fun save(entity: MarketReportEntity): MarketReportEntity
  fun findAll(
    type: ReportType?,
    subject: String?,
    country: String?,
    language: String?,
    sortDir: SortDir
  ): List<MarketReportEntity>
}