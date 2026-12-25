package me.dgk.creditapplicationsystem.controller

import me.dgk.creditapplicationsystem.repository.CustomerRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class CustomerControllerTest {
    @Autowired lateinit var mockMvc: MockMvc
    @Autowired lateinit var customerRepository: CustomerRepository

    @BeforeEach
    fun clean() = customerRepository.deleteAll()

    @Test
    fun `should create a customer and return 201 without the password`() {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
            .andExpect(status().isCreated)
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.firstName").value("Ana"))
            .andExpect(jsonPath("$.cpf").value("28475934625"))
            .andExpect(jsonPath("$.password").doesNotExist())

        val stored = customerRepository.findAll().first().password
        assertThat(stored).isNotEqualTo("12345678").startsWith("$2a$")
    }

    @Test
    fun `should return 409 when the CPF is already registered`() {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.status").value(409))
    }

    @Test
    fun `should return 400 with the invalid fields`() {
        val body = """{"firstName":"","lastName":"Souza","cpf":"123","email":"not-an-email",
            "password":"123","income":-1,"zipCode":"01001-000","street":"Rua Exemplo, 10"}"""
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.details.firstName").exists())
            .andExpect(jsonPath("$.details.cpf").value("Invalid CPF"))
            .andExpect(jsonPath("$.details.email").value("Invalid email"))
            .andExpect(jsonPath("$.details.password").exists())
            .andExpect(jsonPath("$.details.income").value("Cannot be negative"))
    }

    @Test
    fun `should return 404 for an unknown customer`() {
        mockMvc.perform(get("$URL/999"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.exception").value("NotFoundException"))
    }

    @Test
    fun `should update the name and address`() {
        val id = createCustomer()
        val body = """{"firstName":"Ana","lastName":"Lima","income":6200.50,"zipCode":"02002-000","street":"Rua Nova, 5"}"""
        mockMvc.perform(patch("$URL/$id").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.lastName").value("Lima"))
            .andExpect(jsonPath("$.street").value("Rua Nova, 5"))
            .andExpect(jsonPath("$.income").value(6200.50))
    }

    @Test
    fun `should delete a customer and return 204`() {
        val id = createCustomer()
        mockMvc.perform(delete("$URL/$id")).andExpect(status().isNoContent)
        mockMvc.perform(get("$URL/$id")).andExpect(status().isNotFound)
    }

    private fun createCustomer(): Long {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        return customerRepository.findAll().first().id!!
    }

    companion object {
        const val URL = "/api/customers"
        const val VALID_BODY = """{"firstName":"Ana","lastName":"Souza","cpf":"28475934625",
            "email":"ana@example.com","password":"12345678","income":5000,"zipCode":"01001-000","street":"Rua Exemplo, 10"}"""
    }
}
