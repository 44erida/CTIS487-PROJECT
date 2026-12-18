package com.example.ctis487_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MealDao {

    @Insert
    suspend fun insertAll(meals: List<Meal>)

    @Query("SELECT * FROM meals")
    suspend fun getAll(): List<Meal>

    @Query("SELECT * FROM meals WHERE isDishOfTheDay = 1 LIMIT 1")
    suspend fun getDishOfTheDay(): Meal?

    @Query("SELECT * FROM meals WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): Meal?
}