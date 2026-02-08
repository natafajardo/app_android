package com.example.demosqlite.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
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

        // 1. INFLAR EL LAYOUT
        binding = ActivityListaUsuariosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. INICIALIZAR BASE DE DATOS
        val helper = UsuariosSQLiteHelper(this)
        usuarioDAO = UsuarioDAOImpl(helper)

        // 3. CONFIGURAR TOOLBAR (¡FUNCIONA!)
        configurarToolbar()

        // 4. CONFIGURAR LISTA
        configurarRecyclerView()

        // 5. CARGAR DATOS
        cargarDatos()

        // 6. MENSAJE INICIAL
        Toast.makeText(
            this,
            "Toca la esquina SUPERIOR IZQUIERDA para volver",
            Toast.LENGTH_LONG
        ).show()
    }

    // ============================================
    // FUNCIÓN TOOLBAR - VERSIÓN QUE SÍ FUNCIONA
    // ============================================
    private fun configurarToolbar() {
        println(">>> 1. CONFIGURANDO TOOLBAR <<<")

        // A. Conectar Toolbar
        setSupportActionBar(binding.toolbar)

        // B. Configurar ActionBar
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)    // Muestra flecha
            setDisplayShowHomeEnabled(true)    // Hace clicable
            title = "Lista de usuarios"        // Tu título
        }

        // C. ¡IMPORTANTE! Forzar que la flecha sea visible
        binding.toolbar.postDelayed({
            // Si no hay flecha, poner una manualmente
            if (binding.toolbar.navigationIcon == null) {
                println(">>> No hay flecha, poniendo una manual <<<")
                val flecha = androidx.appcompat.content.res.AppCompatResources.getDrawable(
                    this,
                    android.R.drawable.ic_media_previous  // Flecha simple
                )
                flecha?.setTint(android.graphics.Color.WHITE)
                binding.toolbar.navigationIcon = flecha
            }
        }, 100)

        // D. LISTENER PRINCIPAL - Tocar la flecha
        binding.toolbar.setNavigationOnClickListener {
            println(">>> ¡CLIC EN FLECHA CONFIRMADO! <<<")
            Toast.makeText(this, "Volviendo atrás...", Toast.LENGTH_SHORT).show()
            finish()  // Esto CIERRA la Activity
        }

        // E. También escuchar clics en toda la Toolbar
        binding.toolbar.setOnClickListener {
            println(">>> Clic en Toolbar completa <<<")
        }

        println(">>> 2. TOOLBAR CONFIGURADA <<<")
    }

    // ============================================
    // FUNCIÓN PARA MANEJAR LA FLECHA (alternativa)
    // ============================================
    override fun onSupportNavigateUp(): Boolean {
        println(">>> onSupportNavigateUp() LLAMADO <<<")
        Toast.makeText(this, "Regresando...", Toast.LENGTH_SHORT).show()
        finish()
        return true
    }

    // ============================================
    // CONFIGURAR RECYCLERVIEW
    // ============================================
    private fun configurarRecyclerView() {
        adapter = UsuariosAdapter()
        binding.rvUsuarios.layoutManager = LinearLayoutManager(this)
        binding.rvUsuarios.adapter = adapter
    }

    // ============================================
    // CARGAR DATOS
    // ============================================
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