package me.dgk.creditapplicationsystem.dto

import me.dgk.creditapplicationsystem.analysis.CreditAnalysis
import me.dgk.creditapplicationsystem.ennumeration.Status
import me.dgk.creditapplicationsystem.entity.Credit
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class CreditView(
    val creditCode: UUID,
    val creditValue: BigDecimal,
    val dayFirstInstallment: LocalDate,
    val numberOfInstallments: Int,
    val installmentValue: BigDecimal,
    val status: Status,
    val emailCustomer: String?
) {
    constructor(credit: Credit) : this(
        creditCode = credit.creditCode,
        creditValue = credit.creditValue,
        dayFirstInstallment = credit.dayFirstInstallment,
        numberOfInstallments = credit.numberOfInstallments,
        installmentValue = CreditAnalysis.installment(credit.creditValue, credit.numberOfInstallments),
        status = credit.status,
        emailCustomer = credit.customer?.email
    )
}
