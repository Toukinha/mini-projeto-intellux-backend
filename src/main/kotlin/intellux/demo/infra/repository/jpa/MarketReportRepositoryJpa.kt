package intellux.demo.infra.repository.jpa

import intellux.demo.core.domain.market.MarketReportEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface MarketReportRepositoryJpa: JpaRepository<MarketReportEntity, UUID> {
}