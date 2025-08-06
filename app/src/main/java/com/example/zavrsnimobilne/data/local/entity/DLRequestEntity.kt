package com.example.zavrsnimobilne.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "request_dl",
    indices = [Index(value = ["entity", "canton", "municipality", "institution", "year", "month"], unique = true)]
)
data class DLRequestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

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
    val isFavorite: Boolean = false // <-- Dodato isFavorite polje
)