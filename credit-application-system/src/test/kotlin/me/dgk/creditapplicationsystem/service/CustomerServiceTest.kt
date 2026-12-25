package me.dgk.creditapplicationsystem.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import me.dgk.creditapplicationsystem.entity.Address
import me.dgk.creditapplicationsystem.entity.Customer
import me.dgk.creditapplicationsystem.exception.NotFoundException
import me.dgk.creditapplicationsystem.repository.CustomerRepository
import me.dgk.creditapplicationsystem.service.impl.CustomerService
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.security.crypto.password.PasswordEncoder
import java.math.BigDecimal
import java.util.Optional

@ExtendWith(MockKExtension::class)
class CustomerServiceTest {
    @MockK lateinit var customerRepository: CustomerRepository
    @MockK lateinit var passwordEncoder: PasswordEncoder
    @InjectMockKs lateinit var customerService: CustomerService

    @Test
    fun `should hash the password of a new customer`() {
        val customer = buildCustomer()
        every { passwordEncoder.encode("12345678") } returns "hashed"
        every { customerRepository.save(any()) } returns customer

        val saved = customerService.save(customer)

        assertThat(saved.password).isEqualTo("hashed")
        verify(exactly = 1) { customerRepository.save(customer) }
    }

    @Test
    fun `should not hash the password again on update`() {
        val customer = buildCustomer(id = 1L).apply { password = "already-hashed" }
        every { customerRepository.save(any()) } returns customer

        customerService.save(customer)

        assertThat(customer.password).isEqualTo("already-hashed")
        verify(exactly = 0) { passwordEncoder.encode(any()) }
    }

    @Test
    fun `should find a customer by id`() {
        val customer = buildCustomer(id = 1L)
        every { customerRepository.findById(1L) } returns Optional.of(customer)

        assertThat(customerService.findById(1L)).isSameAs(customer)
    }

    @Test
    fun `should throw NotFoundException when the id does not exist`() {
        every { customerRepository.findById(9L) } returns Optional.empty()

        assertThatThrownBy { customerService.findById(9L) }
            .isInstanceOf(NotFoundException::class.java)
            .hasMessage("Customer 9 not found")
    }

    @Test
    fun `should delete an existing customer`() {
        val customer = buildCustomer(id = 1L)
        every { customerRepository.findById(1L) } returns Optional.of(customer)
        every { customerRepository.delete(customer) } just runs

        customerService.delete(1L)

        verify(exactly = 1) { customerRepository.delete(customer) }
    }

    @Test
    fun `should not delete when the customer does not exist`() {
        every { customerRepository.findById(9L) } returns Optional.empty()

        assertThatThrownBy { customerService.delete(9L) }.isInstanceOf(NotFoundException::class.java)
        verify(exactly = 0) { customerRepository.delete(any()) }
    }

    companion object {
        fun buildCustomer(id: Long? = null) = Customer(
            firstName = "Ana",
            lastName = "Souza",
            cpf = "28475934625",
            email = "ana@example.com",
            password = "12345678",
            income = BigDecimal("5000.00"),
            address = Address(zipCode = "01001-000", street = "Rua Exemplo, 10"),
            id = id
        )
    }
}
