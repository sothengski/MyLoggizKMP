package com.example.myloggizkmp.domain.model

import com.example.myloggizkmp.currentTimeMillis

data class BaseModel(
    val createdAt: Long = currentTimeMillis(),
    val updatedAt: Long = currentTimeMillis(),
    val deletedAt: Long? = null,
) {
    val isDeleted: Boolean get() = deletedAt != null

    fun markUpdated(): BaseModel = copy(updatedAt = currentTimeMillis())
    fun markDeleted(): BaseModel = copy(deletedAt = currentTimeMillis(), updatedAt = currentTimeMillis())
}
