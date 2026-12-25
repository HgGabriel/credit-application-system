package me.dgk.creditapplicationsystem.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import me.dgk.creditapplicationsystem.entity.Address
import me.dgk.creditapplicationsystem.entity.Customer
import org.hibernate.validator.constraints.br.CPF
import java.math.BigDecimal

data class CustomerDto(
    @field:NotBlank(message = "Invalid input") val firstName: String,
    @field:NotBlank(message = "Invalid input") val lastName: String,
    @field:NotBlank(message = "Invalid input") @field:CPF(message = "Invalid CPF") val cpf: String,
    @field:NotBlank(message = "Invalid input") @field:Email(message = "Invalid email") val email: String,
    @field:NotBlank(message = "Invalid input") @field:Size(min = 8, message = "Use at least 8 characters") val password: String,
    @field:NotNull(message = "Invalid input") @field:PositiveOrZero(message = "Cannot be negative") val income: BigDecimal,
    @field:NotBlank(message = "Invalid input") val zipCode: String,
    @field:NotBlank(message = "Invalid input") val street: String
) {
    fun toEntity(): Customer = Customer(
        firstName = this.firstName,
        lastName = this.lastName,
        cpf = this.cpf,
        email = this.email,
        password = this.password,
        income = this.income,
        address = Address(zipCode = this.zipCode, street = this.street)
    )
}
