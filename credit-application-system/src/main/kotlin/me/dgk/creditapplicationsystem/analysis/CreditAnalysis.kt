package me.dgk.creditapplicationsystem.analysis

import me.dgk.creditapplicationsystem.ennumeration.Status
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Credit rule kept apart from Spring so it can be tested on its own.
 * Approved when the monthly installment (value / installments, no interest)
 * is at most 30% of the customer's monthly income.
 */
object CreditAnalysis {
    val MAX_INCOME_SHARE: BigDecimal = BigDecimal("0.30")

    fun installment(creditValue: BigDecimal, numberOfInstallments: Int): BigDecimal =
        creditValue.divide(BigDecimal(numberOfInstallments), 2, RoundingMode.HALF_UP)

    fun evaluate(creditValue: BigDecimal, numberOfInstallments: Int, monthlyIncome: BigDecimal): Status {
        val limit: BigDecimal = monthlyIncome.multiply(MAX_INCOME_SHARE)
        return if (installment(creditValue, numberOfInstallments) <= limit) Status.APPROVED else Status.REJECTED
    }
}
