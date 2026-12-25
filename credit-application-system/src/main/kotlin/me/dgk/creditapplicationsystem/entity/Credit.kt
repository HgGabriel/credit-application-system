package me.dgk.creditapplicationsystem.entity

import jakarta.persistence.*
import me.dgk.creditapplicationsystem.ennumeration.Status
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
class Credit(
    @Column(nullable = false, unique = true) val creditCode: UUID = UUID.randomUUID(),
    @Column(nullable = false, precision = 19, scale = 2) val creditValue: BigDecimal = BigDecimal.ZERO,
    @Column(nullable = false) val dayFirstInstallment: LocalDate,
    @Column(nullable = false) val numberOfInstallments: Int = 0,
    @Enumerated var status: Status = Status.IN_PROGRESS,
    @ManyToOne var customer: Customer? = null,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Credit) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String =
        "Credit(id=$id, creditCode=$creditCode, creditValue=$creditValue, status=$status)"
}
