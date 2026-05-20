package com.chartr.app.domain.model

data class User(
    val id: String,
    val name: String,
    val phone: String,
    val age: Int,
    val walletBalance: Double = 200.0
)
