package com.example.ctis487_project

import android.Manifest
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.ctis487_project.DB.AppDatabase
import com.example.ctis487_project.DB.Meal
import com.example.ctis487_project.databinding.ActivityHomePageBinding
import com.example.ctis487_project.recyclerAdapters.safeMealRecyclerAdapter
import com.example.ctis487_project.retrofit.ApiClient
import com.example.ctis487_project.retrofit.ApiService
import com.example.ctis487_project.workers.DailyDishWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.TimeUnit

class HomePage : AppCompatActivity() {
    lateinit var homeBinding: ActivityHomePageBinding
    lateinit var safeMealsAdapter: safeMealRecyclerAdapter
    lateinit var appDB: AppDatabase
    private val notifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        homeBinding = ActivityHomePageBinding.inflate(layoutInflater)
        setContentView(homeBinding.root)

        appDB = AppDatabase.getInstance(this)

        val prefs = getSharedPreferences("allergy_guard_prefs", MODE_PRIVATE)
        if (!prefs.contains("logged_in_email")) {
            finish()
            return
        }
        homeBinding.ivDishImage.setImageResource(R.drawable.meal_chicken_quinoa)
        setupRecyclerView()
        setupSwipeToDelete()
        loadMeals()
        setupBottomNav()
        scheduleDailyDish()
        showUserName()
    }
    private fun scheduleDailyDish() {
        if (Build.VERSION.SDK_INT >= 33) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val request = PeriodicWorkRequestBuilder<DailyDishWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_dish", ExistingPeriodicWorkPolicy.KEEP, request
        )
    }

    private fun playSwipeSound() {
        val player = MediaPlayer.create(this, R.raw.donotpanic) ?: return
        player.setOnCompletionListener { it.release() }
        player.start()
    }
    private fun updateEmptyState() {
        homeBinding.lottieEmpty.visibility =
            if (safeMealsAdapter.itemCount == 0) View.VISIBLE else View.GONE
    }

    private fun setupRecyclerView() {
        val email = getSharedPreferences("allergy_guard_prefs", MODE_PRIVATE)
            .getString("logged_in_email", null) ?: return
        val currentUser =  appDB.userDao().getByEmail(email)

        safeMealsAdapter = safeMealRecyclerAdapter(this, ArrayList(),currentUser)
        homeBinding.rvSafeMeals.layoutManager = LinearLayoutManager(this)
        homeBinding.rvSafeMeals.adapter = safeMealsAdapter
    }

    private fun setupSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return

                val meal = safeMealsAdapter.getItemAt(pos)
                safeMealsAdapter.removeAt(pos)
                playSwipeSound()
                updateEmptyState()
                val user = safeMealsAdapter.currentUser ?: return
                val prefs = getSharedPreferences("allergy_guard_prefs", MODE_PRIVATE)
                val key = "hidden_" + user.id
                val hidden = prefs.getStringSet(key, emptySet()).orEmpty()
                prefs.edit().putStringSet(key, hidden + meal.imageRes).apply()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(homeBinding.rvSafeMeals)
    }

    private fun loadMeals() {
        val apiService = ApiClient.getClient().create(ApiService::class.java)

        apiService.getMeals().enqueue(object : Callback<List<Meal>> {
            override fun onResponse(call: Call<List<Meal>>, response: Response<List<Meal>>) {
                val meals = response.body()
                if (response.isSuccessful && meals != null) {
                    lifecycleScope.launch {
                        val saved = withContext(Dispatchers.IO) {
                            appDB.mealDao().deleteAll()
                            appDB.mealDao().insertAll(meals)
                            appDB.mealDao().getAll()
                        }
                        safeMealsAdapter.updateList(saved)
                        updateEmptyState()
                    }
                } else {
                    showMealsFromDb()
                }
            }

            override fun onFailure(call: Call<List<Meal>>, t: Throwable) {
                showMealsFromDb()
            }
        })
    }

    private fun showUserName() {
        val email = getSharedPreferences("allergy_guard_prefs", MODE_PRIVATE)
            .getString("logged_in_email", null) ?: return

        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) {
                appDB.userDao().getByEmail(email)
            }
            if (user != null) {
                homeBinding.tvGreeting.text = "Hello, ${user.fullName}!"
            }
        }
    }

    private fun showMealsFromDb() {
        lifecycleScope.launch {
            val saved = withContext(Dispatchers.IO) { appDB.mealDao().getAll() }
            safeMealsAdapter.updateList(saved)
            updateEmptyState()
        }
    }

    private fun setupBottomNav() {
        homeBinding.bottomNav.selectedItemId = R.id.nav_home
        homeBinding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true

                R.id.nav_alerts -> {
                    startActivity(Intent(this, AlertsPage::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfilePage::class.java))
                    true
                }
                else -> false
            }
        }
    }
}