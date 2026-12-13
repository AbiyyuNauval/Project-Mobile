package com.example.abiyyu_3tia.Notifikasi

import com.example.abiyyu_3tia.data.model.Pertanyaan

data class NotifikasiModel(
    val kunci: String,
    val section: String,
    val title: String,
    val body: String,
    val time: String,
    val icon: Int,
    val iconBg: Int,
    val iconColor: Int,
    val unread: Boolean,
    val pertanyaan: Pertanyaan
)
