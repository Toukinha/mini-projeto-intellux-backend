package intellux.demo.core.domain.market


import com.fasterxml.jackson.databind.JsonNode
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "market_reports")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
open class MarketReportEntity(
  @Id
  @Column(name = "id", nullable = false, updatable = false)
  open val id: UUID = UUID.randomUUID(),

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  open val createdAt: LocalDateTime = LocalDateTime.now(),

  @Column(name = "type", insertable = false, updatable = false)
  @Enumerated(EnumType.STRING)
  open val type: ReportType? = null,

  @Column(name = "subject", nullable = false)
  open var subject: String,

  @Column(name = "country")
  open var country: String? = null,

  @Column(name = "language")
  open var language: String? = null,

  @Column(name = "max_results")
  open var maxResults: Int? = null,

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "request", columnDefinition = "jsonb")
  open var request: JsonNode? = null,

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "result", columnDefinition = "jsonb", nullable = false)
  open var result: JsonNode
)
