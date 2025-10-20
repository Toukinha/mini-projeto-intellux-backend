package intellux.demo.infra.repository

import intellux.demo.core.domain.market.MarketReportEntity
import intellux.demo.core.domain.market.ReportType
import intellux.demo.core.domain.market.SortDir
import intellux.demo.core.repository.MarketReportRepositoryInterface
import intellux.demo.infra.repository.jpa.MarketReportRepositoryJpa
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Repository

@Repository
class MarketReportRepository(
  private val entityManager: EntityManager,
  private val jpaRepository: MarketReportRepositoryJpa
) : MarketReportRepositoryInterface {
  override fun save(entity: MarketReportEntity): MarketReportEntity {
    return jpaRepository.save(entity)
  }

  override fun findAll(
    type: ReportType?,
    subject: String?,
    country: String?,
    language: String?,
    sortDir: SortDir
  ): List<MarketReportEntity> {

    val sb = StringBuilder(
      """
    SELECT mr
    FROM MarketReportEntity mr
    """.trimIndent()
    )

    val where = mutableListOf<String>()

    if (type != null) {
      where += "mr.type = :type"
    }
    if (!subject.isNullOrBlank()) {
      where += "LOWER(mr.subject) LIKE LOWER(:subject)"
    }
    if (!country.isNullOrBlank()) {
      where += "mr.country = :country"
    }
    if (!language.isNullOrBlank()) {
      where += "mr.language = :language"
    }

    if (where.isNotEmpty()) {
      sb.append(" WHERE ").append(where.joinToString(" AND "))
    }

    val dir = if (sortDir == SortDir.ASC) "ASC" else "DESC"
    sb.append(" ORDER BY mr.createdAt $dir, mr.id $dir")

    val jpql = sb.toString()

    val query = entityManager
      .createQuery(jpql, MarketReportEntity::class.java)
      .apply {
        if (type != null) setParameter("type", type)
        if (!subject.isNullOrBlank()) setParameter("subject", "%${subject.trim()}%")
        if (!country.isNullOrBlank()) setParameter("country", country)
        if (!language.isNullOrBlank()) setParameter("language", language)
      }

    return query.resultList
  }
}