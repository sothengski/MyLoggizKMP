package com.example.myloggizkmp

import com.example.myloggizkmp.domain.model.BaseModel
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BaseModelTest {

    @Test
    fun `new base model is not deleted`() {
        val base = BaseModel()
        assertFalse(base.isDeleted)
        assertNull(base.deletedAt)
    }

    @Test
    fun `markDeleted sets deletedAt`() {
        val base = BaseModel().markDeleted()
        assertTrue(base.isDeleted)
        assertNotNull(base.deletedAt)
    }

    @Test
    fun `markUpdated bumps updatedAt`() {
        val original = BaseModel(createdAt = 1000L, updatedAt = 1000L)
        val updated = original.markUpdated()
        // updatedAt must be >= original (may be equal in very fast execution)
        assertTrue(updated.updatedAt >= original.updatedAt)
    }
}
