package com.example.ctis487_project.DB

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [User::class, Meal::class, Allergy::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun mealDao(): MealDao
    abstract fun allergyDao(): AllergyDao
}