package me.dgk.creditapplicationsystem.analysis

import me.dgk.creditapplicationsystem.ennumeration.Status
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class CreditAnalysisTest {

    @Test
    fun `should split the value into installments with two decimals`() {
        assertThat(CreditAnalysis.installment(BigDecimal("1000.00"), 3)).isEqualByComparingTo("333.33")
    }

    @Test
    fun `should approve when the installment is below 30 percent of the income`() {
        assertThat(CreditAnalysis.evaluate(BigDecimal("12000"), 12, BigDecimal("5000"))).isEqualTo(Status.APPROVED)
    }

    @Test
    fun `should approve when the installment is exactly 30 percent of the income`() {
        assertThat(CreditAnalysis.evaluate(BigDecimal("18000"), 12, BigDecimal("5000"))).isEqualTo(Status.APPROVED)
    }

    @Test
    fun `should reject when the installment is above 30 percent of the income`() {
        assertThat(CreditAnalysis.evaluate(BigDecimal("18012"), 12, BigDecimal("5000"))).isEqualTo(Status.REJECTED)
    }

    @Test
    fun `should reject any credit when the customer has no income`() {
        assertThat(CreditAnalysis.evaluate(BigDecimal("100"), 10, BigDecimal.ZERO)).isEqualTo(Status.REJECTED)
    }
}
