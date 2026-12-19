package com.example.ctis487_project

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_project.DB.AppDatabase
import com.example.ctis487_project.DB.Meal
import com.example.ctis487_project.databinding.ActivityHomePageBinding
import com.example.ctis487_project.recyclerAdapters.safeMealRecyclerAdapter
import com.example.ctis487_project.retrofit.ApiClient
import com.example.ctis487_project.retrofit.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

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
        safeMealsAdapter = safeMealRecyclerAdapter(this,mealsArr)
        homeBinding.rvSafeMeals.adapter = safeMealsAdapter

        layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        homeBinding.rvSafeMeals.layoutManager = layoutManager

        val appDB = AppDatabase.getInstance(this)
        val apiService = ApiClient.getClient().create(ApiService::class.java)

        apiService.getMeals().enqueue(object : Callback<List<Meal>> {
            override fun onResponse(call: Call<List<Meal>>, response: Response<List<Meal>>) {
                val meals = response.body()
                if (response.isSuccessful && meals != null) {
                    appDB.mealDao().deleteAll()
                    appDB.mealDao().insertAll(meals)
                    mealsArr.clear()
                    mealsArr.addAll(appDB.mealDao().getAll())
                    safeMealsAdapter.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<List<Meal>>, t: Throwable) {
                mealsArr.clear()
                mealsArr.addAll(appDB.mealDao().getAll())
                safeMealsAdapter.notifyDataSetChanged()
            }
        })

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