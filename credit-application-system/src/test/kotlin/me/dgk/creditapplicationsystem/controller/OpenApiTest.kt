package me.dgk.creditapplicationsystem.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiTest {
    @Autowired lateinit var mockMvc: MockMvc

    @Test
    fun `should publish the API documentation`() {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.info.title").value("Credit Application System"))
            .andExpect(jsonPath("$.paths['/api/credits']").exists())
            .andExpect(jsonPath("$.paths['/api/customers/{id}']").exists())
    }

    @Test
    fun `should serve the Swagger UI`() {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk)
    }
}
