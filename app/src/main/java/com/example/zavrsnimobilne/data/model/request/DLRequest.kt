package com.example.zavrsnimobilne.data.model.request

data class DLRequest(
    val entity: String?,
    val canton: String?,
    val municipality: String?,
    val institution: String?,
    val year: Int,
    val month: Int,
    val dateUpdate: String?,
    val maleTotal: Int,
    val femaleTotal: Int,
    val total: Int,
    val isFavorite: Boolean = false
)