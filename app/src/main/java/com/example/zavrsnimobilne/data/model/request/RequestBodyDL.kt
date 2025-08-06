package com.example.zavrsnimobilne.data.model.request

data class RequestBodyDL(
    val updateDate: String,
    val entityId: Int,
    val cantonId: Int,
    val municipalityId: Int,
    val year: String,
    val month: String
)
