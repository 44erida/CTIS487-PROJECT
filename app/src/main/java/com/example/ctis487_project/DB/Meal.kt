package com.example.ctis487_project.DB

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "meals")
data class Meal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val swapTip: String,
    val imageRes: String,
    val prepMinutes: Int,
    val calories: Int,
    val recipe: String,
    val allergens: String,
    val dietTags: String,
    val isDishOfTheDay: Boolean = false
)