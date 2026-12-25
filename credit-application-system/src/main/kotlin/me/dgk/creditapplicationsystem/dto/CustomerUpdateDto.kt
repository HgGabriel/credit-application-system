package me.dgk.creditapplicationsystem.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import me.dgk.creditapplicationsystem.entity.Customer
import java.math.BigDecimal

data class CustomerUpdateDto(
    @field:NotBlank(message = "Invalid input") val firstName: String,
    @field:NotBlank(message = "Invalid input") val lastName: String,
    @field:NotNull(message = "Invalid input") @field:PositiveOrZero(message = "Cannot be negative") val income: BigDecimal,
    @field:NotBlank(message = "Invalid input") val zipCode: String,
    @field:NotBlank(message = "Invalid input") val street: String
) {
    fun applyTo(customer: Customer): Customer = customer.apply {
        firstName = this@CustomerUpdateDto.firstName
        lastName = this@CustomerUpdateDto.lastName
        income = this@CustomerUpdateDto.income
        address.zipCode = this@CustomerUpdateDto.zipCode
        address.street = this@CustomerUpdateDto.street
    }
}
