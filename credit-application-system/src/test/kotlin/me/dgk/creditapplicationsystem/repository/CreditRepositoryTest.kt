package me.dgk.creditapplicationsystem.repository

import me.dgk.creditapplicationsystem.entity.Address
import me.dgk.creditapplicationsystem.entity.Credit
import me.dgk.creditapplicationsystem.entity.Customer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@DataJpaTest
class CreditRepositoryTest {
    @Autowired lateinit var creditRepository: CreditRepository
    @Autowired lateinit var entityManager: TestEntityManager

    private lateinit var customer: Customer
    private lateinit var first: Credit
    private lateinit var second: Credit

    @BeforeEach
    fun setUp() {
        customer = entityManager.persist(
            Customer(
                firstName = "Ana", lastName = "Souza", cpf = "28475934625", email = "ana@example.com",
                password = "12345678", address = Address("01001-000", "Rua Exemplo, 10")
            )
        )
        first = entityManager.persist(buildCredit(BigDecimal("1500.75")))
        second = entityManager.persist(buildCredit(BigDecimal("320.10")))
        entityManager.flush()
        entityManager.clear()
    }

    @Test
    fun `should find a credit by its code`() {
        val found = creditRepository.findByCreditCode(first.creditCode)

        assertThat(found).isNotNull
        assertThat(found!!.creditValue).isEqualByComparingTo("1500.75")
    }

    @Test
    fun `should return null for an unknown code`() {
        assertThat(creditRepository.findByCreditCode(UUID.randomUUID())).isNull()
    }

    @Test
    fun `should list every credit of a customer`() {
        val credits = creditRepository.findAllByCustomerId(customer.id!!)

        assertThat(credits).extracting<UUID> { it.creditCode }
            .containsExactlyInAnyOrder(first.creditCode, second.creditCode)
    }

    @Test
    fun `should keep the cents of the credit value`() {
        val found = creditRepository.findByCreditCode(second.creditCode)!!

        assertThat(found.creditValue).isEqualByComparingTo("320.10")
    }

    private fun buildCredit(value: BigDecimal) = Credit(
        creditValue = value,
        dayFirstInstallment = LocalDate.now().plusDays(30),
        numberOfInstallments = 10,
        customer = customer
    )
}
