package com.swe.studyplanner.model

data class Account(
    val id: Int,
    val username: String,
    val passwordHash: String,
    val salt: String,
    val iterations: Int
)