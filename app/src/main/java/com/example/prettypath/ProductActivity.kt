package com.example.prettypath
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.Toast
import com.google.firebase.database.*

class ProductActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_product)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val ref = FirebaseDatabase.getInstance().getReference("products")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Product>()

                for (child in snapshot.children) {
                    val p = child.getValue(Product::class.java)
                    if (p != null) list.add(p)
                }

                recyclerView.adapter = ProductAdapter(list)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}