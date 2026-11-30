package com.example.abiyyu_3tia.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "draf")
data class DrafEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mapel: String,
    val jenjang: String,
    val judul: String,
    val isi: String,
    val updatedAt: Long = System.currentTimeMillis()
)
