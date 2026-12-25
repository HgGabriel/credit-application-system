package me.dgk.creditapplicationsystem.service.impl

import me.dgk.creditapplicationsystem.entity.Customer
import me.dgk.creditapplicationsystem.exception.NotFoundException
import me.dgk.creditapplicationsystem.repository.CustomerRepository
import me.dgk.creditapplicationsystem.service.ICustomerService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class CustomerService(
    private val customerRepository: CustomerRepository,
    private val passwordEncoder: PasswordEncoder
) : ICustomerService {

    override fun save(customer: Customer): Customer {
        // Only a new customer carries a raw password; an update keeps the stored hash
        if (customer.id == null) customer.password = passwordEncoder.encode(customer.password)
        return this.customerRepository.save(customer)
    }

    override fun findById(id: Long): Customer = this.customerRepository.findById(id).orElseThrow {
        NotFoundException("Customer $id not found")
    }

    override fun delete(id: Long) {
        val customer: Customer = this.findById(id)
        this.customerRepository.delete(customer)
    }
}
