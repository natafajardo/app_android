package com.example.demosqlite.ui.activities

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demosqlite.R
import com.example.demosqlite.databinding.ActivityListaUsuariosBinding
import com.example.demosqlite.data.dao.UsuarioDAO
import com.example.demosqlite.data.dao.UsuarioDAOImpl
import com.example.demosqlite.data.database.UsuariosSQLiteHelper
import com.example.demosqlite.ui.adapters.UsuariosAdapter

class ListaUsuariosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaUsuariosBinding
    private lateinit var usuarioDAO: UsuarioDAO
    private lateinit var adapter: UsuariosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //  Inflar el layout
        binding = ActivityListaUsuariosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar base de datos
        val helper = UsuariosSQLiteHelper(this)
        usuarioDAO = UsuarioDAOImpl(helper)

        // Configurar toolbarbotón atrás
        configurarToolbar()

        //  Configurar lista
        configurarRecyclerView()

        // Cargar datos
        cargarDatos()

        // Mensaje inicial
        Toast.makeText(
            this,
            "Toca la esquina SUPERIOR IZQUIERDA para volver",
            Toast.LENGTH_LONG
        ).show()
    }


    // TOOLBAR BOTÓN ATRÁS

    private fun configurarToolbar() {
        // Versión 100% segura que NO falla por null safety
        val btnBack = binding.root.findViewById<ImageButton?>(R.id.btnFlechaAtras)
        btnBack?.setOnClickListener {
            Toast.makeText(this, "Volviendo atrás...", Toast.LENGTH_SHORT).show()
            finish()
        }
    }


    // CONFIGURAR RECYCLERVIEW

    private fun configurarRecyclerView() {
        adapter = UsuariosAdapter()
        binding.rvUsuarios.layoutManager = LinearLayoutManager(this)
        binding.rvUsuarios.adapter = adapter
    }


    // CARGAR DATOS

    private fun cargarDatos() {
        val idTexto = intent.getStringExtra("ID_USUARIO")
        val id = idTexto?.toIntOrNull() ?: -1

        val lista = if (id == -1) {
            usuarioDAO.leerUsuarios()
        } else {
            val usuario = usuarioDAO.leerUsuarioPorId(id)
            if (usuario != null) listOf(usuario) else emptyList()
        }

        adapter.actualizarLista(lista)
    }
}
