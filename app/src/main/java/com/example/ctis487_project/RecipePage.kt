package com.example.ctis487_project

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ctis487_project.databinding.ActivityRecipePageBinding

class RecipePage : AppCompatActivity() {
    lateinit var recipeBinding: ActivityRecipePageBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recipeBinding = ActivityRecipePageBinding.inflate(layoutInflater)
        setContentView(recipeBinding.root)

        var name = intent.getStringExtra("name")
        var recipe = intent.getStringExtra("meal_recipe")

        recipeBinding.tvRecipeName.text = name
        recipeBinding.tvRecipeDetails.text = recipe
        recipeBinding.ivMealPhoto.setImageResource(intent.getIntExtra("photo", R.drawable.food))

        recipeBinding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomePage::class.java))
                    true
                }

                R.id.nav_alerts -> {
                    startActivity(Intent(this, AlertsPage::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfilePage::class.java))
                    true}
                else -> false
            }
        }
    }
}