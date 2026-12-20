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
                    val prefs = getSharedPreferences("allergy_guard_prefs", MODE_PRIVATE)
                    if (prefs.getBoolean("deleted_" + normalizedEmail, false)) continue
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

            dialogBinding.btnLogin.setOnClickListener {
                if (dialogBinding.etUserMail.text.isNullOrBlank() || dialogBinding.etUserPassword.text.isNullOrBlank()){
                    Toast.makeText(
                        this@MainPage,
                        "Email or password cannot be blank",
                        Toast.LENGTH_LONG
                    ).show()
                }
                else if (appDB.userDao().getByEmail(dialogBinding.etUserMail.text.toString())!=null){
                    val user = appDB.userDao().getByEmail(dialogBinding.etUserMail.text.toString())
                    if(user!!.password.equals(dialogBinding.etUserPassword.text.toString())){
                        openUserProfile(user.email)
                        dialog.dismiss()
                    }
                    else{
                        Toast.makeText(
                            this@MainPage,
                            "Incorrect password",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                else{
                    Toast.makeText(
                        this@MainPage,
                        "No user with that email was found.",
                        Toast.LENGTH_LONG
                    ).show()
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
            if (fullName.isNullOrBlank() || email.isNullOrBlank() || password.isNullOrBlank()){
                Toast.makeText(
                    this@MainPage,
                    "Name, email or password cannot be blank",
                    Toast.LENGTH_SHORT
                ).show()
            }
            else {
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