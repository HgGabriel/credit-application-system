package me.dgk.creditapplicationsystem.controller

import io.swagger.v3.oas.annotations.Hidden
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Hidden
@Controller
class HomeController {
    // Opening the root URL lands on the interactive docs
    @GetMapping("/")
    fun home(): String = "redirect:/swagger-ui/index.html"
}
