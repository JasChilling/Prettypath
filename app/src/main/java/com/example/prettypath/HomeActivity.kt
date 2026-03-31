package com.example.prettypath
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import com.example.prettypath.R
class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_home)

        val productsBtn = findViewById<Button>(R.id.productsBtn)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)
        val loginBtn = findViewById<Button>(R.id.loginBtn)

        productsBtn.setOnClickListener {
            startActivity(Intent(this, ProductActivity::class.java))
        }

        logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        loginBtn.setOnClickListener{
            startActivity(Intent(this, LoginActivity::class.java))

        }

    }
}