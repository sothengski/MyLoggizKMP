package com.example.myloggizkmp.domain.model

import com.example.myloggizkmp.uuid

data class Category(
    val id: String = uuid(),
    val name: String,
    val description: String = "",
    val color: String = "#6200EE",
    val iconThumbnail: String = "📁",
    val isActive: Boolean = true,
    val base: BaseModel = BaseModel(),
)

val predefinedColors = listOf(
    "#F44336", "#E91E63", "#9C27B0", "#673AB7",
    "#3F51B5", "#2196F3", "#00BCD4", "#009688",
    "#4CAF50", "#FF9800", "#FF5722", "#795548",
)

val predefinedIcons = listOf(
    "📁", "💼", "🏠", "🎯", "📚", "💪", "🛒",
    "💰", "✈️", "🍔", "🎮", "🎨", "🔧", "📱", "🌿",
)
