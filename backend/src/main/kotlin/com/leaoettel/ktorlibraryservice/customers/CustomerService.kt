package com.leaoettel.ktorlibraryservice.customers
import at.favre.lib.crypto.bcrypt.BCrypt

class CustomerService(
    private val repository: CustomerRepository,
) {
    private fun hashPassword(password: String): String {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray())
    }

    suspend fun createCustomer(request: CreateCustomerRequest): CustomerWriteResult {
        val normalizedEmail = request.email.lowercase().trim()
        // Check if email already exists
        if (repository.findCustomerByEmail(normalizedEmail) != null) {
            return CustomerWriteResult.Error.AlreadyExists
        }

        val hashedPw = hashPassword(request.password)

        val customerEntity = request.copy(email = normalizedEmail).toCustomerEntity(hashedPw)

        val savedCustomer = repository.save(customerEntity)

        return CustomerWriteResult.Success(savedCustomer.toCustomerResponse())
    }

    suspend fun getAllCustomers(
        page: Int? = null,
        size: Int? = null,
        email: String? = null,
        name: String? = null,
    ): CustomerReadResult {
        if (page != null && page < 1) {
            return CustomerReadResult.Error.InvalidParameters("Page must be greater than or equal to 1")
        }
        if (size != null && (size < 1 || size > 100)) {
            return CustomerReadResult.Error.InvalidParameters("Size must be between 1 and 100")
        }
        val normalizedEmail = email?.lowercase()?.trim()
        val customers = repository.findAll(page, size, normalizedEmail, name).map { it.toCustomerResponse() }
        return CustomerReadResult.ListSuccess(customers)
    }

    suspend fun getCustomerById(id: Int): CustomerReadResult {
        val customerEntity = repository.findCustomerById(id) ?: return CustomerReadResult.Error.NotFound
        return CustomerReadResult.Success(customerEntity.toCustomerResponse())
    }

    suspend fun updateCustomer(
        id: Int,
        request: UpdateCustomerRequest,
    ): CustomerWriteResult {
        val normalizedEmail = request.email?.lowercase()?.trim()

        // Check if new email already exists for other user
        normalizedEmail?.let { newEmail ->
            val existing = repository.findCustomerByEmail(newEmail)
            if (existing != null && existing.id != id) {
                return CustomerWriteResult.Error.AlreadyExists
            }
        }

        // Hash password if present
        val passwordToSave = request.password?.let { hashPassword(it) }

        val updated = repository.update(id, request.name, normalizedEmail, passwordToSave)
        return if (updated) {
            // Return updated customer
            val entity = repository.findCustomerById(id)
            if (entity != null) {
                CustomerWriteResult.Success(entity.toCustomerResponse())
            } else {
                CustomerWriteResult.Error.NotFound
            }
        } else {
            CustomerWriteResult.Error.NotFound
        }
    }

    suspend fun deleteCustomerByID(id: Int): CustomerWriteResult {
        val deleted = repository.delete(id)
        return if (deleted) CustomerWriteResult.Deleted else CustomerWriteResult.Error.NotFound
    }
}
