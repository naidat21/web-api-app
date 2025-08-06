package com.example.zavrsnimobilne.data.model.request


data class DLRequestResponse(
    val errors: List<String>,
    val result: List<DLRequest>
)
