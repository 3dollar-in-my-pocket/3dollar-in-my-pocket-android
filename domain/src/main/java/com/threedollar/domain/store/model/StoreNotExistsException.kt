package com.threedollar.domain.store.model

class StoreNotExistsException(
    override val message: String?
) : Exception(message)
