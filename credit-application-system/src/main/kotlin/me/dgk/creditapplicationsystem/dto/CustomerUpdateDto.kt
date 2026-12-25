package me.dgk.creditapplicationsystem.dto

import jakarta.validation.constraints.NotBlank
import me.dgk.creditapplicationsystem.entity.Customer

data class CustomerUpdateDto(
    @field:NotBlank(message = "Invalid input") val firstName: String,
    @field:NotBlank(message = "Invalid input") val lastName: String,
    @field:NotBlank(message = "Invalid input") val zipCode: String,
    @field:NotBlank(message = "Invalid input") val street: String
) {
    fun applyTo(customer: Customer): Customer = customer.apply {
        firstName = this@CustomerUpdateDto.firstName
        lastName = this@CustomerUpdateDto.lastName
        address.zipCode = this@CustomerUpdateDto.zipCode
        address.street = this@CustomerUpdateDto.street
    }
}
