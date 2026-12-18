package com.example.ctis487_project.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.ctis487_project.DB.User

@Entity(
    tableName = "allergies",
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId")]
)
data class Allergy(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int, //in here we are using id to connect with our users
    val name: String //this is what they are allergic to
)