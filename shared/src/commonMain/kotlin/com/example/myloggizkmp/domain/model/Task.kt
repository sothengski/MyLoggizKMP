package com.example.myloggizkmp.domain.model

import com.example.myloggizkmp.uuid

data class Task(
    val id: String = uuid(),
    val name: String,
    val description: String = "",
    val imageThumbnail: String? = null,
    val images: List<String> = emptyList(),
    val isActive: Boolean = true,
    val categoryIds: List<String> = emptyList(),
    val isComplete: Boolean = false,
    val reminderDateTime: Long? = null,
    val notificationMinutesBefore: Int? = null,
    val base: BaseModel = BaseModel(),
)
