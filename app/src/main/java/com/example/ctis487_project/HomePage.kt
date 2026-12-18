package com.example.ctis487_project

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_project.DB.Meal
import com.example.ctis487_project.databinding.ActivityHomePageBinding
import com.example.ctis487_project.recyclerAdapters.safeMealRecyclerAdapter

class HomePage : AppCompatActivity() {
    lateinit var homeBinding : ActivityHomePageBinding
    lateinit var safeMealsAdapter: safeMealRecyclerAdapter
    lateinit var mealsArr : ArrayList<Meal>
    lateinit var layoutManager: LinearLayoutManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        homeBinding = ActivityHomePageBinding.inflate(layoutInflater)
        setContentView(homeBinding.root)

        mealsArr = ArrayList<Meal>()
        mealsArr.add(Meal(0,"Burger","Salad","idk",12,500,"no","no","no",true))
        safeMealsAdapter = safeMealRecyclerAdapter(this,mealsArr)
        homeBinding.rvSafeMeals.adapter = safeMealsAdapter

        layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        homeBinding.rvSafeMeals.layoutManager = layoutManager

        /*  homeBinding.btnSeeAllMeals.setOnClickListener {

          }*/

        homeBinding.bottomNav.selectedItemId = R.id.nav_home
        homeBinding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomePage::class.java))
                    true
                }
                R.id.nav_search -> {
                    startActivity(Intent(this, AdditivesPage::class.java))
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