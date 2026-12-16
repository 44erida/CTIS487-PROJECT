package com.example.ctis487_project

import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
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
        }
    }
}