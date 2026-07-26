package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordPin: String = "1234",
    val fullName: String,
    val role: String,
    val email: String,
    val phone: String = "",
    val isCurrentUser: Boolean = false,
    val isGoogleAccount: Boolean = false,
    val isPhoneAccount: Boolean = false,
    val googleIdToken: String = "",
    val photoUrl: String = ""
)
