package com.example.ctis487_project

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ctis487_project.databinding.ActivityAlertsPageBinding

class AlertsPage : AppCompatActivity() {
    lateinit var alertsBinding: ActivityAlertsPageBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        alertsBinding = ActivityAlertsPageBinding.inflate(layoutInflater)
        setContentView(alertsBinding.root)
        alertsBinding.bottomNav.selectedItemId = R.id.nav_alerts
        alertsBinding.bottomNav.setOnItemSelectedListener { item ->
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
                R.id.nav_profile -> { startActivity(Intent(this, ProfilePage::class.java))
                true}
                else -> false
            }
        }
    }
}