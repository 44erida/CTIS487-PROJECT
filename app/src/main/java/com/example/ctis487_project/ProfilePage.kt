package com.example.ctis487_project

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ctis487_project.DB.AppDatabase
import com.example.ctis487_project.DB.User
import com.example.ctis487_project.databinding.ActivityProfilePageBinding
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch

class ProfilePage : AppCompatActivity() {
    lateinit var profileBinding: ActivityProfilePageBinding
    lateinit var appDb: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profileBinding = ActivityProfilePageBinding.inflate(layoutInflater)
        setContentView(profileBinding.root)

        appDb = AppDatabase.getInstance(this)

        val prefs = getSharedPreferences("allergy_guard_prefs", MODE_PRIVATE)

        val email = intent.getStringExtra("USER_EMAIL")
            ?: prefs.getString("logged_in_email", null)

        if (email != null) {
            lifecycleScope.launch {
                val user = appDb.userDao().getByEmail(email)

                if (user != null) {
                    profileBinding.tvFullNameDisplay.text = user.fullName
                    profileBinding.tvEmailDisplay.text = user.email
                    applyCheckedChips(profileBinding.chipGroupProfileAllergies, user.allergies)
                    applyCheckedChips(profileBinding.chipGroupProfileRestrictions, user.restrictions)
                }
            }
        }


        profileBinding.btnUpdateProfile.setOnClickListener {
            if (email != null) {
                val user = appDb.userDao().getByEmail(email)
                val allergiesUpdated =
                    profileBinding.chipGroupProfileAllergies.checkedChipIds.map { chipId ->
                        profileBinding.chipGroupProfileAllergies.findViewById<Chip>(chipId).text.toString()
                    }
                val allergiesString = allergiesUpdated.joinToString(",")
                val restrictionsUpdated =
                    profileBinding.chipGroupProfileRestrictions.checkedChipIds.map { chipId ->
                        profileBinding.chipGroupProfileRestrictions.findViewById<Chip>(chipId).text.toString()
                    }
                val restrictionsString = restrictionsUpdated.joinToString(",")

                appDb.userDao().update(User(user!!.id,user.fullName,user.email,user.password,restrictionsString,allergiesString))
            }
        }

        profileBinding.btnDeleteAcc.setOnClickListener {
            if (email != null) {
                val user = appDb.userDao().getByEmail(email)

                if (user!= null){
                AlertDialog.Builder(this)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to delete your account?")
                    .setPositiveButton("OK") { _, _ ->

                        appDb.userDao().delete(user)
                        prefs.edit()
                            .putBoolean("deleted_" + user.email.trim().lowercase(), true)
                            .remove("hidden_" + user.id)
                            .remove("logged_in_email")
                            .apply()
                        androidx.work.WorkManager.getInstance(this).cancelUniqueWork("daily_dish")
                        androidx.core.app.NotificationManagerCompat.from(this).cancel(1)
                        val intent = Intent(this@ProfilePage, MainPage::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                    }
                    .setNegativeButton("Cancel") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
            }
        }

        profileBinding.bottomNav.selectedItemId = R.id.nav_profile

        profileBinding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomePage::class.java))
                    true
                }
                R.id.nav_alerts -> {
                    startActivity(Intent(this, AlertsPage::class.java))
                    true
                }
                R.id.nav_profile -> true
                else -> false
            }
        }
        profileBinding.btnLogout.setOnClickListener {
            prefs.edit().remove("logged_in_email").apply()
            startActivity(
                Intent(this, MainPage::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }
    private fun applyCheckedChips(chipGroup: ChipGroup, savedCsv: String?) {
        val savedValues = savedCsv
            ?.split(",")
            ?.map { it.trim().lowercase() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()

        chipGroup.clearCheck()

        for (i in 0 until chipGroup.childCount) {
            val child = chipGroup.getChildAt(i)
            if (child is Chip) {
                child.isChecked = child.text.toString().trim().lowercase() in savedValues
            }
        }
    }
}