package com.leaoettel.ktorlibraryservice.customers
import at.favre.lib.crypto.bcrypt.BCrypt

class CustomerService(
    private val repository: CustomerRepository,
) {
    private fun hashPassword(password: String): String {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray())
    }

    suspend fun createCustomer(request: CreateCustomerRequest): CustomerResult {
        val normalizedEmail = request.email.lowercase().trim()
        // Check if email already exists
        if (repository.findCustomerByEmail(normalizedEmail) != null) {
            return CustomerResult.AlreadyExists
        }

        val hashedPw = hashPassword(request.password)

        val customerEntity = request.copy(email = normalizedEmail).toCustomerEntity(hashedPw)

        val savedCustomer = repository.save(customerEntity)

        return CustomerResult.Success(savedCustomer.toCustomerResponse())
    }

    suspend fun getAllCustomers(
        page: Int? = null,
        size: Int? = null,
        email: String? = null,
        name: String? = null,
    ): CustomerResult {
        if (page != null && page < 1) {
            return CustomerResult.InvalidParameters("Page must be greater than or equal to 1")
        }
        if (size != null && (size < 1 || size > 100)) {
            return CustomerResult.InvalidParameters("Size must be between 1 and 100")
        }
        val normalizedEmail = email?.lowercase()?.trim()
        val customers = repository.findAll(page, size, normalizedEmail, name).map { it.toCustomerResponse() }
        return CustomerResult.ListSuccess(customers)
    }

    suspend fun getCustomerById(id: Int): CustomerResult {
        val customerEntity = repository.findCustomerById(id) ?: return CustomerResult.NotFound
        return CustomerResult.Success(customerEntity.toCustomerResponse())
    }

    suspend fun updateCustomer(
        id: Int,
        request: UpdateCustomerRequest,
    ): CustomerResult {
        val normalizedEmail = request.email?.lowercase()?.trim()

        // Check if new email already exists for other user
        normalizedEmail?.let { newEmail ->
            val existing = repository.findCustomerByEmail(newEmail)
            if (existing != null && existing.id != id) {
                return CustomerResult.AlreadyExists
            }
        }

        // Hash password if present
        val passwordToSave = request.password?.let { hashPassword(it) }

        val updated = repository.update(id, request.name, normalizedEmail, passwordToSave)
        return if (updated) {
            // Return updated customer
            val entity = repository.findCustomerById(id)
            if (entity != null) {
                CustomerResult.Success(entity.toCustomerResponse())
            } else {
                CustomerResult.NotFound
            }
        } else {
            CustomerResult.NotFound
        }
    }

    suspend fun deleteCustomerByID(id: Int): CustomerResult {
        val deleted = repository.delete(id)
        return if (deleted) CustomerResult.Deleted else CustomerResult.NotFound
    }
}
