package me.dgk.creditapplicationsystem.dto

import jakarta.validation.constraints.Future
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import me.dgk.creditapplicationsystem.entity.Credit
import me.dgk.creditapplicationsystem.entity.Customer
import java.math.BigDecimal
import java.time.LocalDate

data class CreditDto(
    @field:NotNull(message = "Invalid input") @field:Positive(message = "Must be greater than zero") val creditValue: BigDecimal,
    @field:NotNull(message = "Invalid input") @field:Future(message = "Must be a future date") val dayFirstInstallment: LocalDate,
    @field:Min(value = 1, message = "At least 1 installment") @field:Max(value = 48, message = "At most 48 installments") val numberOfInstallments: Int,
    @field:NotNull(message = "Invalid input") val customerId: Long
) {
    fun toEntity(): Credit = Credit(
        creditValue = this.creditValue,
        dayFirstInstallment = this.dayFirstInstallment,
        numberOfInstallments = this.numberOfInstallments,
        customer = Customer(cpf = "", id = this.customerId)
    )
}
