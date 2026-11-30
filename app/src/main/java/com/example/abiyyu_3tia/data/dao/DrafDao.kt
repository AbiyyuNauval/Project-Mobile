package com.example.abiyyu_3tia.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.abiyyu_3tia.data.entity.DrafEntity

@Dao
interface DrafDao {

    @Query("SELECT * FROM draf ORDER BY updatedAt DESC")
    suspend fun getAll(): List<DrafEntity>

    @Insert
    suspend fun insert(draf: DrafEntity)

    @Update
    suspend fun update(draf: DrafEntity)

    @Delete
    suspend fun delete(draf: DrafEntity)

    @Query("DELETE FROM draf WHERE id = :id")
    suspend fun deleteById(id: Int)
}
