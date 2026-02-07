package com.example.smartground

data class UserModel(
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val role: String = "USER",
    val ownerRequest: String = "NONE"
)
