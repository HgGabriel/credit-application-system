package me.dgk.creditapplicationsystem.controller

import jakarta.validation.Valid
import me.dgk.creditapplicationsystem.dto.CustomerDto
import me.dgk.creditapplicationsystem.dto.CustomerUpdateDto
import me.dgk.creditapplicationsystem.dto.CustomerView
import me.dgk.creditapplicationsystem.entity.Customer
import me.dgk.creditapplicationsystem.service.ICustomerService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/api/customers")
class CustomerController(private val customerService: ICustomerService) {

    @PostMapping
    fun saveCustomer(@RequestBody @Valid customerDto: CustomerDto): ResponseEntity<CustomerView> {
        val saved: Customer = this.customerService.save(customerDto.toEntity())
        val location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(saved.id).toUri()
        return ResponseEntity.created(location).body(CustomerView(saved))
    }

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): ResponseEntity<CustomerView> =
        ResponseEntity.ok(CustomerView(this.customerService.findById(id)))

    @PatchMapping("/{id}")
    fun updateCustomer(
        @PathVariable id: Long, @RequestBody @Valid customerUpdateDto: CustomerUpdateDto
    ): ResponseEntity<CustomerView> {
        val customer: Customer = customerUpdateDto.applyTo(this.customerService.findById(id))
        return ResponseEntity.ok(CustomerView(this.customerService.save(customer)))
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCustomer(@PathVariable id: Long) = this.customerService.delete(id)
}
