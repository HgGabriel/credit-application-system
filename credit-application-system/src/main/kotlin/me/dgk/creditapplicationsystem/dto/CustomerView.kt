package me.dgk.creditapplicationsystem.dto

import me.dgk.creditapplicationsystem.entity.Customer
import java.math.BigDecimal

data class CustomerView(
    val id: Long?,
    val firstName: String,
    val lastName: String,
    val cpf: String,
    val email: String,
    val income: BigDecimal,
    val zipCode: String,
    val street: String
) {
    constructor(customer: Customer) : this(
        id = customer.id,
        firstName = customer.firstName,
        lastName = customer.lastName,
        cpf = customer.cpf,
        email = customer.email,
        income = customer.income,
        zipCode = customer.address.zipCode,
        street = customer.address.street
    )
}
