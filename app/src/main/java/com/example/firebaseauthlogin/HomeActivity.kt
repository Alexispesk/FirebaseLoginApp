package com.example.firebaseauthlogin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialManagerCallback
import androidx.credentials.exceptions.ClearCredentialException
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.firebaseauthlogin.adapter.ProductoAdapter
import com.example.firebaseauthlogin.model.Producto
import com.facebook.login.LoginManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var credentialManager: CredentialManager
    private lateinit var btnLogout: Button
    private lateinit var btnCargarDemo: Button
    private lateinit var tvWelcome: TextView
    private lateinit var rvProductos: RecyclerView
    private lateinit var adapter: ProductoAdapter
    private lateinit var productosRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()
        credentialManager = CredentialManager.create(this)
        productosRef = FirebaseDatabase.getInstance().getReference("productos")

        btnLogout = findViewById(R.id.btnLogout)
        btnCargarDemo = findViewById(R.id.btnCargarDemo)
        tvWelcome = findViewById(R.id.tvWelcome)
        rvProductos = findViewById(R.id.rvProductos)

        adapter = ProductoAdapter(mutableListOf())
        rvProductos.layoutManager = LinearLayoutManager(this)
        rvProductos.adapter = adapter

        val email = auth.currentUser?.email ?: auth.currentUser?.displayName ?: "Usuario"
        tvWelcome.text = "Inicio - $email"

        btnLogout.setOnClickListener {
            cerrarSesion()
        }

        btnCargarDemo.setOnClickListener {
            cargarDatosDemo()
        }

        escucharProductos()
    }

    private fun escucharProductos() {
        productosRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lista = mutableListOf<Producto>()
                for (item in snapshot.children) {
                    val producto = item.getValue(Producto::class.java)
                    if (producto != null) {
                        lista.add(producto)
                    }
                }
                adapter.actualizarLista(lista)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@HomeActivity,
                    error.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun cargarDatosDemo() {
        val demo = listOf(
            Producto(
                id = "1",
                nombre = "Cepillo dental",
                descripcion = "Cepillo de cerdas suaves",
                precio = 8.50,
                imageUrl = "https://images.unsplash.com/photo-1559591937-abc7f6c8f2f5?auto=format&fit=crop&w=600&q=80"
            ),
            Producto(
                id = "2",
                nombre = "Pasta dental",
                descripcion = "Pasta con protección anticaries",
                precio = 12.90,
                imageUrl = "https://images.unsplash.com/photo-1607619056574-7b8d3ee536b2?auto=format&fit=crop&w=600&q=80"
            ),
            Producto(
                id = "3",
                nombre = "Enjuague bucal",
                descripcion = "Enjuague refrescante de menta",
                precio = 15.00,
                imageUrl = "https://images.unsplash.com/photo-1588776814546-1ffcf47267a5?auto=format&fit=crop&w=600&q=80"
            )
        )

        for (producto in demo) {
            productosRef.child(producto.id).setValue(producto)
        }

        Toast.makeText(this, "Datos demo cargados", Toast.LENGTH_SHORT).show()
    }

    private fun cerrarSesion() {
        auth.signOut()
        LoginManager.getInstance().logOut()

        credentialManager.clearCredentialStateAsync(
            ClearCredentialStateRequest(),
            null,
            ContextCompat.getMainExecutor(this),
            object : CredentialManagerCallback<Void?, ClearCredentialException> {
                override fun onResult(result: Void?) {
                    volverAlLogin()
                }

                override fun onError(e: ClearCredentialException) {
                    volverAlLogin()
                }
            }
        )
    }

    private fun volverAlLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
