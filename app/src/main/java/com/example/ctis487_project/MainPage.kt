package com.example.ctis487_project

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.ctis487_project.databinding.PageMainBinding
import com.example.ctis487_project.databinding.LoginDialogBinding


class MainPage : AppCompatActivity() {
    lateinit var mainBinding: PageMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = PageMainBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        mainBinding.tvLoginPrompt.setOnClickListener {
            val dialog = Dialog(this)
            val dialogBinding = LoginDialogBinding.inflate(layoutInflater)
            dialog.setContentView(dialogBinding.root)
            dialog.show()
            dialog.window?.setLayout((resources.displayMetrics.widthPixels * 0.9).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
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
            val intent = Intent(this, ProfilePage::class.java)
            startActivity(intent)
        }
    }
}