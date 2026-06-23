package com.example.myloggizkmp.domain.model

data class User(
    val id: String = "local_user",
    val name: String = "",
    val email: String = "",
    val profilePictureUrl: String? = null,
)
