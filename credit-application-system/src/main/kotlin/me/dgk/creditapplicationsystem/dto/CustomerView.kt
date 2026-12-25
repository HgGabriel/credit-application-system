package me.dgk.creditapplicationsystem.dto

import me.dgk.creditapplicationsystem.entity.Customer

data class CustomerView(
    val id: Long?,
    val firstName: String,
    val lastName: String,
    val cpf: String,
    val email: String,
    val zipCode: String,
    val street: String
) {
    constructor(customer: Customer) : this(
        id = customer.id,
        firstName = customer.firstName,
        lastName = customer.lastName,
        cpf = customer.cpf,
        email = customer.email,
        zipCode = customer.address.zipCode,
        street = customer.address.street
    )
}
