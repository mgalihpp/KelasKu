package com.mgalihpp.kelasku.data.model

/**
 * Represents application user
 */
data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val university: String? = null,
    val major: String? = null,
    val semester: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)
