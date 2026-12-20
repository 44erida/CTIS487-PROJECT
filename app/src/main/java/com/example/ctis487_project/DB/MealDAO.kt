package com.example.ctis487_project.DB

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MealDao {

    @Insert
    fun insertAll(meals: List<Meal>)

    @Query("SELECT * FROM meals")
    fun getAll(): List<Meal>

    @Query("SELECT * FROM meals WHERE isDishOfTheDay = 1 LIMIT 1")
    fun getDishOfTheDay(): Meal?

    @Query("SELECT * FROM meals WHERE id = :id LIMIT 1")
    fun getById(id: Int): Meal?

    @Query("SELECT COUNT(*) FROM meals")
    fun getCount(): Int

    @Query("DELETE FROM meals")
    fun deleteAll()

    @Query("DELETE FROM meals WHERE id = :id")
    fun deleteById(id: Int)
}