package me.dgk.creditapplicationsystem.service.impl

import me.dgk.creditapplicationsystem.analysis.CreditAnalysis
import me.dgk.creditapplicationsystem.entity.Credit
import me.dgk.creditapplicationsystem.exception.BusinessException
import me.dgk.creditapplicationsystem.exception.NotFoundException
import me.dgk.creditapplicationsystem.repository.CreditRepository
import me.dgk.creditapplicationsystem.service.ICreditService
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.*

@Service
class CreditService(
    private val creditRepository: CreditRepository, private val customerService: CustomerService
) : ICreditService {
    override fun save(credit: Credit): Credit {
        this.validateDayFirstInstallment(credit.dayFirstInstallment)
        val owner = customerService.findById(credit.customer?.id!!)
        credit.apply {
            customer = owner
            status = CreditAnalysis.evaluate(creditValue, numberOfInstallments, owner.income)
        }
        return this.creditRepository.save(credit)
    }

    override fun findAllByCustomer(customerId: Long): List<Credit> =
        this.creditRepository.findAllByCustomerId(customerId)

    override fun findByCreditCode(customerId: Long, creditCode: UUID): Credit {
        val credit: Credit = this.creditRepository.findByCreditCode(creditCode)
            ?: throw NotFoundException("Credit code $creditCode not found")
        // Same answer as "not found", so nobody can probe which codes exist for other customers
        return if (credit.customer?.id == customerId) credit
        else throw NotFoundException("Credit code $creditCode not found")
    }

    private fun validateDayFirstInstallment(dayFirstInstallment: LocalDate) {
        val limit: LocalDate = LocalDate.now().plusMonths(MAX_MONTHS_TO_FIRST_INSTALLMENT)
        if (dayFirstInstallment.isAfter(limit)) {
            throw BusinessException("The first installment must be within $MAX_MONTHS_TO_FIRST_INSTALLMENT months")
        }
    }

    companion object {
        const val MAX_MONTHS_TO_FIRST_INSTALLMENT = 3L
    }
}