package com.example.satuhati.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pregnancy_profiles")
data class PregnancyProfileEntity(
    @PrimaryKey
    val coupleId: String,
    val hphtMillis: Long,
    val updatedAt: Long = System.currentTimeMillis()
)
