package com.example.abiyyu_3tia.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.abiyyu_3tia.data.entity.PertanyaanEntity

@Dao
interface PertanyaanDao {

    @Query("SELECT * FROM pertanyaan ORDER BY createdAt DESC")
    suspend fun getAll(): List<PertanyaanEntity>

    @Insert
    suspend fun insert(pertanyaan: PertanyaanEntity)

    @Delete
    suspend fun delete(pertanyaan: PertanyaanEntity)
}
