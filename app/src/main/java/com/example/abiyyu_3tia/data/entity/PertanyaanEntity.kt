package com.example.abiyyu_3tia.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pertanyaan")
data class PertanyaanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val mapel: String,
    val jenjang: String,
    val judul: String,
    val isi: String,
    val createdAt: Long = System.currentTimeMillis()
)
