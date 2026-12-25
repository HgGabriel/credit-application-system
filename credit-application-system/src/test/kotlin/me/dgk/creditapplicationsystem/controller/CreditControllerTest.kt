package me.dgk.creditapplicationsystem.controller

import me.dgk.creditapplicationsystem.entity.Address
import me.dgk.creditapplicationsystem.entity.Customer
import me.dgk.creditapplicationsystem.repository.CreditRepository
import me.dgk.creditapplicationsystem.repository.CustomerRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
class CreditControllerTest {
    @Autowired lateinit var mockMvc: MockMvc
    @Autowired lateinit var customerRepository: CustomerRepository
    @Autowired lateinit var creditRepository: CreditRepository

    private var customerId: Long = 0

    @BeforeEach
    fun setUp() {
        creditRepository.deleteAll()
        customerRepository.deleteAll()
        customerId = customerRepository.save(
            Customer(
                firstName = "Ana", lastName = "Souza", cpf = "28475934625", email = "ana@example.com",
                password = "12345678", income = BigDecimal("5000.00"), address = Address("01001-000", "Rua Exemplo, 10")
            )
        ).id!!
    }

    @Test
    fun `should create a credit and keep the cents`() {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(LocalDate.now().plusDays(20))))
            .andExpect(status().isCreated)
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.creditValue").value(1500.75))
            .andExpect(jsonPath("$.installmentValue").value(125.06))
            .andExpect(jsonPath("$.status").value("APPROVED"))
            .andExpect(jsonPath("$.emailCustomer").value("ana@example.com"))
    }

    @Test
    fun `should reject a credit whose installment is above 30 percent of the income`() {
        val json = """{"creditValue":36000,"dayFirstInstallment":"${LocalDate.now().plusDays(10)}",
            "numberOfInstallments":12,"customerId":$customerId}"""
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.installmentValue").value(3000.00))
            .andExpect(jsonPath("$.status").value("REJECTED"))
    }

    @Test
    fun `should return 400 when the first installment is more than 3 months away`() {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(LocalDate.now().plusMonths(4))))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.exception").value("BusinessException"))
    }

    @Test
    fun `should return 400 for a past date and too many installments`() {
        val json = """{"creditValue":100,"dayFirstInstallment":"${LocalDate.now().minusDays(1)}",
            "numberOfInstallments":60,"customerId":$customerId}"""
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.details.dayFirstInstallment").exists())
            .andExpect(jsonPath("$.details.numberOfInstallments").value("At most 48 installments"))
    }

    @Test
    fun `should return 404 when the customer does not exist`() {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(LocalDate.now().plusDays(5), 999)))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should list the credits of a customer`() {
        repeat(2) {
            mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(LocalDate.now().plusDays(10))))
        }
        mockMvc.perform(get(URL).param("customerId", "$customerId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
    }

    @Test
    fun `should hide a credit from another customer`() {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(LocalDate.now().plusDays(10))))
        val code = creditRepository.findAll().first().creditCode

        mockMvc.perform(get("$URL/$code").param("customerId", "$customerId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.creditCode").value(code.toString()))
        mockMvc.perform(get("$URL/$code").param("customerId", "${customerId + 1}"))
            .andExpect(status().isNotFound)
    }

    private fun body(firstInstallment: LocalDate, customer: Long = customerId) =
        """{"creditValue":1500.75,"dayFirstInstallment":"$firstInstallment","numberOfInstallments":12,"customerId":$customer}"""

    companion object {
        const val URL = "/api/credits"
    }
}
