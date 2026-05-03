package com.leaoettel.ktorlibraryservice.customers

fun CreateCustomerRequest.toCustomerEntity(hashedPw: String): CustomerEntity {
    return CustomerEntity(
        name = name,
        email = email,
        password = hashedPw,
    )
}

fun CustomerEntity.toCustomerResponse(): CustomerResponse {
    return CustomerResponse(
        id = requireNotNull(id) { "Customer ID must not be null when mapping to Model" },
        name = name,
        email = email,
    )
}
