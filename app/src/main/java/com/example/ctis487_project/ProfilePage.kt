package com.example.ctis487_project

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ctis487_project.databinding.ActivityProfilePageBinding
import kotlin.jvm.java

class ProfilePage : AppCompatActivity() {
    lateinit var profileBinding : ActivityProfilePageBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profileBinding = ActivityProfilePageBinding.inflate(layoutInflater)
        setContentView(profileBinding.root)

        profileBinding.bottomNav.selectedItemId = R.id.nav_profile

        profileBinding.bottomNav.setOnItemSelectedListener { item ->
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
                R.id.nav_profile -> true // Already on ProfilePage
                else -> false
            }
        }

        profileBinding.btnLogout.setOnClickListener {
            finish()
            startActivity(Intent(this, MainPage::class.java))
        }
    }
}