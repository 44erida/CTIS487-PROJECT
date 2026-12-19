package com.example.ctis487_project

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ctis487_project.DB.User
import com.example.ctis487_project.DB.AppDatabase
import com.example.ctis487_project.databinding.PageMainBinding
import com.example.ctis487_project.databinding.LoginDialogBinding
import com.google.android.material.chip.Chip
import com.example.ctis487_project.retrofit.ApiClient
import com.example.ctis487_project.retrofit.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainPage : AppCompatActivity() {
    lateinit var mainBinding: PageMainBinding
    lateinit var appDB : AppDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = PageMainBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        appDB = AppDatabase.getInstance(this)

        val apiService = ApiClient.getClient().create(ApiService::class.java)
        apiService.getUsers().enqueue(object : Callback<List<User>> {
            override fun onResponse(call: Call<List<User>>, response: Response<List<User>>) {
                val remoteUsers = response.body() ?: return
                for (u in remoteUsers) {
                    val normalizedEmail = u.email.trim().lowercase()
                    if (appDB.userDao().getByEmail(normalizedEmail) == null) {
                        appDB.userDao().insert(u.copy(id = 0, email = normalizedEmail))
                    }
                }
            }

            override fun onFailure(call: Call<List<User>>, t: Throwable) { }
        })

        mainBinding.tvLoginPrompt.setOnClickListener {
            val dialog = Dialog(this)
            val dialogBinding = LoginDialogBinding.inflate(layoutInflater)
            dialog.setContentView(dialogBinding.root)
            dialog.show()
            dialog.window?.setLayout((resources.
            displayMetrics.widthPixels * 0.9).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT)

            dialogBinding.tilPassword.editText?.setOnEditorActionListener{ _, actionId, event ->
                val isEnter = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
                val isDone = actionId == EditorInfo.IME_ACTION_DONE

                if (isEnter || isDone) {
                    dialog.dismiss()
                    val intent = Intent(this, ProfilePage::class.java)
                    startActivity(intent)
                    true
                } else {
                    false
                }
            }
        }
        mainBinding.btnCreateAccount.setOnClickListener {
            val fullName = mainBinding.etFullName.text.toString()
            val email = mainBinding.etUserMail.text.toString()
            val password: String = mainBinding.etUserPassword.text.toString()
            val selectedAllergies = mainBinding.chipGroupAllergies.checkedChipIds.map { chipId ->
                mainBinding.chipGroupAllergies.findViewById<Chip>(chipId).text.toString()
            }
            val allergiesString = selectedAllergies.joinToString(",")
            val selectedRestrictions =
                mainBinding.chipGroupRestrictions.checkedChipIds.map { chipId ->
                    mainBinding.chipGroupRestrictions.findViewById<Chip>(chipId).text.toString()
                }
            val restrictionsString = selectedRestrictions.joinToString(",")
            val user = User(0, fullName, email, password, restrictionsString, allergiesString)

            val existingUser = appDB.userDao().getByEmail(email)

            if (existingUser != null) {
                Toast.makeText(
                    this@MainPage,
                    "An account with this email already exists.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                appDB.userDao().insert(user)
                Toast.makeText(
                    this@MainPage,
                    "Account created!",
                    Toast.LENGTH_SHORT
                ).show()
                openUserProfile(user.email)
            }
        }

        }
    private fun openUserProfile(email: String) {
        getSharedPreferences("allergy_guard_prefs", MODE_PRIVATE)
            .edit()
            .putString("logged_in_email", email)
            .apply()

        val intent = Intent(this, ProfilePage::class.java).apply {
            putExtra("USER_EMAIL", email)
        }
        startActivity(intent)
    }
}