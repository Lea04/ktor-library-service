package com.leaoettel.ktorlibraryservice.plugins

import com.leaoettel.ktorlibraryservice.auth.LoginRequest
import com.leaoettel.ktorlibraryservice.books.CreateBookRequest
import com.leaoettel.ktorlibraryservice.categories.CreateCategoryRequest
import com.leaoettel.ktorlibraryservice.customers.CreateCustomerRequest
import com.leaoettel.ktorlibraryservice.customers.UpdateCustomerRequest
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.requestvalidation.RequestValidation
import io.ktor.server.plugins.requestvalidation.ValidationResult
import org.apache.commons.validator.routines.EmailValidator

fun Application.configureValidation() {
    val emailValidator = EmailValidator.getInstance()

    install(RequestValidation) {
        validate<CreateCustomerRequest> { request ->
            val reasons = mutableListOf<String>()
            if (!emailValidator.isValid(request.email)) {
                reasons.add("Invalid Email-Address")
            }
            if (request.name.isBlank()) {
                reasons.add("Name cannot be blank")
            }

            if (reasons.isEmpty()) {
                ValidationResult.Valid
            } else {
                ValidationResult.Invalid(reasons.joinToString(", "))
            }
        }

        validate<UpdateCustomerRequest> { request ->
            val reasons = mutableListOf<String>()
            request.email?.let {
                if (!emailValidator.isValid(it)) {
                    reasons.add("Invalid Email-Address")
                }
            }
            request.name?.let {
                if (it.isBlank()) {
                    reasons.add("Name cannot be blank")
                }
            }

            if (reasons.isEmpty()) {
                ValidationResult.Valid
            } else {
                ValidationResult.Invalid(reasons.joinToString(", "))
            }
        }

        validate<LoginRequest> { request ->
            if (request.email == "admin@library.com" || emailValidator.isValid(request.email)) {
                ValidationResult.Valid
            } else {
                ValidationResult.Invalid("Invalid Email-Address")
            }
        }

        validate<CreateCategoryRequest> { request ->
            if (request.name.isBlank()) {
                ValidationResult.Invalid("Category name cannot be blank")
            } else {
                ValidationResult.Valid
            }
        }

        validate<CreateBookRequest> { request ->
            val reasons = mutableListOf<String>()
            if (request.title.isBlank()) reasons.add("Title cannot be blank")
            if (request.author.isBlank()) reasons.add("Author cannot be blank")

            if (reasons.isEmpty()) {
                ValidationResult.Valid
            } else {
                ValidationResult.Invalid(reasons.joinToString(", "))
            }
        }
    }
}
