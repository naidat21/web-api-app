package com.example.zavrsnimobilne.data.model.issued

data class ApiResponse(
    val errors: List<String>,
    val result: List<DLCard>
)
