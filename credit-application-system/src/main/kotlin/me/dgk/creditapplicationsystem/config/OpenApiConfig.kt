package me.dgk.creditapplicationsystem.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {
    @Bean
    fun openApi(): OpenAPI = OpenAPI().info(
        Info()
            .title("Credit Application System")
            .version("1.0.0")
            .description(
                "Register customers, request credit and check its analysis. " +
                    "A credit is approved when the installment fits in 30% of the customer's monthly income."
            )
    )
}
