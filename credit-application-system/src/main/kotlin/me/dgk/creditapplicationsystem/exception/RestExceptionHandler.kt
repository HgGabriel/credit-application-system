package me.dgk.creditapplicationsystem.exception

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import java.time.LocalDateTime

@RestControllerAdvice
class RestExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ExceptionDetails> {
        val errors: MutableMap<String, String?> = HashMap()
        ex.bindingResult.allErrors.forEach { error ->
            val fieldName: String = (error as? FieldError)?.field ?: error.objectName
            errors[fieldName] = error.defaultMessage
        }
        return build(HttpStatus.BAD_REQUEST, "Bad Request! Check the documentation", ex, errors)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentTypeMismatchException::class)
    fun handleUnreadable(ex: Exception): ResponseEntity<ExceptionDetails> =
        build(HttpStatus.BAD_REQUEST, "Bad Request! Check the documentation", ex, mutableMapOf("body" to "Malformed or missing value"))

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleConflict(ex: DataIntegrityViolationException): ResponseEntity<ExceptionDetails> =
        build(HttpStatus.CONFLICT, "Conflict! Check the documentation", ex, mutableMapOf("cause" to "CPF or email already registered"))

    @ExceptionHandler(BusinessException::class)
    fun handleBusiness(ex: BusinessException): ResponseEntity<ExceptionDetails> =
        build(HttpStatus.BAD_REQUEST, "Bad Request! Check the documentation", ex, mutableMapOf("cause" to ex.message))

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(ex: NotFoundException): ResponseEntity<ExceptionDetails> =
        build(HttpStatus.NOT_FOUND, "Not Found! Check the documentation", ex, mutableMapOf("cause" to ex.message))

    private fun build(
        status: HttpStatus, title: String, ex: Exception, details: MutableMap<String, String?>
    ): ResponseEntity<ExceptionDetails> = ResponseEntity.status(status).body(
        ExceptionDetails(
            title = title,
            timestamp = LocalDateTime.now(),
            status = status.value(),
            exception = ex.javaClass.simpleName,
            details = details
        )
    )
}
