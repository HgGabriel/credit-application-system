package me.dgk.creditapplicationsystem.entity

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
class Customer(
    @Column(nullable = false) var firstName: String = "",
    @Column(nullable = false) var lastName: String = "",
    @Column(nullable = false, unique = true) val cpf: String,
    @Column(nullable = false, unique = true) var email: String = "",
    @Column(nullable = false) var password: String = "",
    @Column(nullable = false, precision = 19, scale = 2) var income: BigDecimal = BigDecimal.ZERO,
    @Column(nullable = false) @Embedded var address: Address = Address(),
    @OneToMany(
        fetch = FetchType.LAZY,
        cascade = [CascadeType.REMOVE, CascadeType.PERSIST],
        mappedBy = "customer"
    ) var credits: MutableList<Credit> = mutableListOf(),
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null
) {
    // Identity by id only: a data class would walk customer -> credits -> customer forever
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Customer) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String = "Customer(id=$id, firstName='$firstName', lastName='$lastName')"
}
