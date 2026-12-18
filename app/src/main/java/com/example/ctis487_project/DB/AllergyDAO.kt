package com.example.ctis487_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AllergyDao {

    @Insert
    suspend fun insertAll(allergies: List<Allergy>)

    @Query("SELECT * FROM allergies WHERE userId = :userId")
    suspend fun getByUser(userId: Int): List<Allergy>

    @Query("DELETE FROM allergies WHERE userId = :userId")
    suspend fun deleteByUser(userId: Int)
}