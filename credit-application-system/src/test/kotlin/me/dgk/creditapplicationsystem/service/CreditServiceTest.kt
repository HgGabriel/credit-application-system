package me.dgk.creditapplicationsystem.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import me.dgk.creditapplicationsystem.ennumeration.Status
import me.dgk.creditapplicationsystem.entity.Credit
import me.dgk.creditapplicationsystem.entity.Customer
import me.dgk.creditapplicationsystem.exception.BusinessException
import me.dgk.creditapplicationsystem.exception.NotFoundException
import me.dgk.creditapplicationsystem.repository.CreditRepository
import me.dgk.creditapplicationsystem.service.impl.CreditService
import me.dgk.creditapplicationsystem.service.impl.CustomerService
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@ExtendWith(MockKExtension::class)
class CreditServiceTest {
    @MockK lateinit var creditRepository: CreditRepository
    @MockK lateinit var customerService: CustomerService
    @InjectMockKs lateinit var creditService: CreditService

    private val customer: Customer = CustomerServiceTest.buildCustomer(id = 1L)

    @Test
    fun `should save a credit linked to the customer`() {
        val credit = buildCredit(dayFirstInstallment = LocalDate.now().plusDays(20))
        every { customerService.findById(1L) } returns customer
        every { creditRepository.save(credit) } returns credit

        val saved = creditService.save(credit)

        assertThat(saved.customer).isSameAs(customer)
        assertThat(saved.status).isEqualTo(Status.APPROVED)
        verify(exactly = 1) { creditRepository.save(credit) }
    }

    @Test
    fun `should reject the credit when the installment is above 30 percent of the income`() {
        // 5000 income -> 1500 limit; 36000 in 12 installments = 3000 a month
        val credit = Credit(
            creditValue = BigDecimal("36000.00"),
            dayFirstInstallment = LocalDate.now().plusDays(10),
            numberOfInstallments = 12,
            customer = customer
        )
        every { customerService.findById(1L) } returns customer
        every { creditRepository.save(credit) } returns credit

        assertThat(creditService.save(credit).status).isEqualTo(Status.REJECTED)
    }

    @Test
    fun `should reject a first installment more than 3 months away`() {
        val credit = buildCredit(dayFirstInstallment = LocalDate.now().plusMonths(3).plusDays(1))

        assertThatThrownBy { creditService.save(credit) }
            .isInstanceOf(BusinessException::class.java)
            .hasMessage("The first installment must be within 3 months")
        verify(exactly = 0) { creditRepository.save(any()) }
    }

    @Test
    fun `should accept a first installment exactly 3 months away`() {
        val credit = buildCredit(dayFirstInstallment = LocalDate.now().plusMonths(3))
        every { customerService.findById(1L) } returns customer
        every { creditRepository.save(credit) } returns credit

        assertThat(creditService.save(credit)).isSameAs(credit)
    }

    @Test
    fun `should list the credits of a customer`() {
        val credits = listOf(buildCredit(), buildCredit())
        every { creditRepository.findAllByCustomerId(1L) } returns credits

        assertThat(creditService.findAllByCustomer(1L)).hasSize(2)
    }

    @Test
    fun `should find a credit by code for its own customer`() {
        val credit = buildCredit()
        every { creditRepository.findByCreditCode(credit.creditCode) } returns credit

        assertThat(creditService.findByCreditCode(1L, credit.creditCode)).isSameAs(credit)
    }

    @Test
    fun `should throw NotFoundException when the code does not exist`() {
        val code = UUID.randomUUID()
        every { creditRepository.findByCreditCode(code) } returns null

        assertThatThrownBy { creditService.findByCreditCode(1L, code) }
            .isInstanceOf(NotFoundException::class.java)
    }

    @Test
    fun `should not show a credit to another customer`() {
        val credit = buildCredit()
        every { creditRepository.findByCreditCode(credit.creditCode) } returns credit

        assertThatThrownBy { creditService.findByCreditCode(2L, credit.creditCode) }
            .isInstanceOf(NotFoundException::class.java)
    }

    private fun buildCredit(dayFirstInstallment: LocalDate = LocalDate.now().plusDays(10)) = Credit(
        creditValue = BigDecimal("1500.75"),
        dayFirstInstallment = dayFirstInstallment,
        numberOfInstallments = 12,
        customer = Customer(cpf = "", id = 1L)
    ).also { if (it.customer?.id == 1L) it.customer = customer }
}
