package me.dgk.creditapplicationsystem.controller

import jakarta.validation.Valid
import me.dgk.creditapplicationsystem.dto.CreditDto
import me.dgk.creditapplicationsystem.dto.CreditView
import me.dgk.creditapplicationsystem.dto.CreditViewList
import me.dgk.creditapplicationsystem.entity.Credit
import me.dgk.creditapplicationsystem.service.ICreditService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.util.UUID

@RestController
@RequestMapping("/api/credits")
class CreditController(private val creditService: ICreditService) {

    @PostMapping
    fun saveCredit(@RequestBody @Valid creditDto: CreditDto): ResponseEntity<CreditView> {
        val saved: Credit = this.creditService.save(creditDto.toEntity())
        val location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{creditCode}").queryParam("customerId", creditDto.customerId)
            .buildAndExpand(saved.creditCode).toUri()
        return ResponseEntity.created(location).body(CreditView(saved))
    }

    @GetMapping
    fun findAllByCustomerId(@RequestParam customerId: Long): ResponseEntity<List<CreditViewList>> =
        ResponseEntity.ok(this.creditService.findAllByCustomer(customerId).map { CreditViewList(it) })

    @GetMapping("/{creditCode}")
    fun findByCreditCode(
        @RequestParam customerId: Long, @PathVariable creditCode: UUID
    ): ResponseEntity<CreditView> =
        ResponseEntity.ok(CreditView(this.creditService.findByCreditCode(customerId, creditCode)))
}
