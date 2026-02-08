package com.example.demosqlite.ui.activities

// ===== IMPORTS =====

// Android base
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity


// Validar formato email
import android.util.Patterns

// Snackbar mensajes
import com.google.android.material.snackbar.Snackbar

// Binding del layout activity_main.xml
import com.example.demosqlite.databinding.ActivityMainBinding

// DAO y modelo
import com.example.demosqlite.data.model.Usuario
import com.example.demosqlite.data.dao.UsuarioDAO
import com.example.demosqlite.data.dao.UsuarioDAOImpl
import com.example.demosqlite.data.database.UsuariosSQLiteHelper

// ====================

class MainActivity : AppCompatActivity() {

    // Binding → conecta XML con Kotlin
    private lateinit var binding: ActivityMainBinding

    // DAO → ejecuta CRUD
    private lateinit var usuarioDAO: UsuarioDAO


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inflar layout con ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar base de datos
        val dbHelper = UsuariosSQLiteHelper(this)
        usuarioDAO = UsuarioDAOImpl(dbHelper)

        // Configurar botones
        configurarListeners()
    }

    // función para guardar datos antes de rotar
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putString("ID", binding.etId.text.toString())
        outState.putString("NOMBRE", binding.etNombre.text.toString())
        outState.putString("EMAIL", binding.etEmail.text.toString())
    }

    // función para restaurar datos antes de rotar
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)

        binding.etId.setText(savedInstanceState.getString("ID"))
        binding.etNombre.setText(savedInstanceState.getString("NOMBRE"))
        binding.etEmail.setText(savedInstanceState.getString("EMAIL"))
    }

    // =========================
    // LISTENERS BOTONES
    // =========================
    private fun configurarListeners() {

        // INSERTAR
        binding.btnInsertar.setOnClickListener {
            insertarUsuario()
        }

        // ACTUALIZAR
        binding.btnActualizar.setOnClickListener {
            actualizarUsuario()
        }

        // BORRAR
        binding.btnBorrar.setOnClickListener {
            borrarUsuario()
        }

        // CONSULTAR
        binding.btnConsultar.setOnClickListener {
            consultarUsuario()
        }

        // BORRA TODOS
        binding.btnBorrarTodos?.setOnClickListener {
            val borrados = usuarioDAO.borrarTodosLosUsuarios()
            mostrarMensaje("Usuarios eliminados: $borrados")
        }

    }


    // =========================
    // VALIDAR NOMBRE + EMAIL
    // =========================
    private fun validarCampos(): Boolean {

        var valido = true

        val nombre = binding.etNombre.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()

        // ---- NOMBRE VACÍO ----
        if (nombre.isEmpty()) {
            binding.tilNombre.error = "El nombre es obligatorio"
            valido = false
        } else {
            binding.tilNombre.error = null
        }

        // ---- EMAIL VACÍO ----
        if (email.isEmpty()) {
            binding.tilEmail.error = "El email es obligatorio"
            valido = false
        }
        // ---- FORMATO EMAIL ----
        else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Formato de email inválido"
            valido = false
        } else {
            binding.tilEmail.error = null
        }

        return valido
    }


    // =========================
    // INSERTAR
    // =========================
    private fun insertarUsuario() {

        // Validar campos
        if (!validarCampos()) return

        // Crear objeto Usuario
        val usuario = Usuario(
            nombre = binding.etNombre.text.toString(),
            email = binding.etEmail.text.toString()
        )

        // Ejecutar INSERT en SQLite
        val id = usuarioDAO.insertarUsuario(usuario)

        if (id != -1L) {
            mostrarMensaje("Usuario insertado con ID: $id")
            limpiarCampos()
        } else {
            mostrarMensaje("Error al insertar usuario")
        }
    }


    // =========================
    // ACTUALIZAR
    // =========================
    private fun actualizarUsuario() {

        val idTexto = binding.etId.text.toString().trim()

        // Validar ID vacío
        if (idTexto.isEmpty()) {
            binding.tilId.error = "ID obligatorio para actualizar"
            return
        } else {
            binding.tilId.error = null
        }

        val id = idTexto.toInt()

        // Validar nombre + email
        if (!validarCampos()) return

        val usuario = Usuario(
            id = id,
            nombre = binding.etNombre.text.toString(),
            email = binding.etEmail.text.toString()
        )

        val filas = usuarioDAO.actualizarUsuario(usuario)

        if (filas > 0) {
            mostrarMensaje("Usuario actualizado")
            limpiarCampos()
        } else {
            mostrarMensaje("No existe usuario con ese ID")
        }
    }


    // =========================
    // BORRAR
    // =========================
    private fun borrarUsuario() {

        val idTexto = binding.etId.text.toString().trim()

        // Validar ID obligatorio
        if (idTexto.isEmpty()) {
            binding.tilId.error = "ID obligatorio para borrar"
            return
        } else {
            binding.tilId.error = null
        }

        val filas = usuarioDAO.borrarUsuario(idTexto.toInt())

        if (filas > 0) {
            mostrarMensaje("Usuario eliminado")
            limpiarCampos()
        } else {
            mostrarMensaje("No existe usuario con ese ID")
        }
    }


    // =========================
    // CONSULTAR
    // =========================
    private fun consultarUsuario() {

        val idTexto = binding.etId.text.toString().trim()

        val intent = Intent(this, ListaUsuariosActivity::class.java)

        // Si hay ID → lo enviamos
        if (idTexto.isNotEmpty()) {
            intent.putExtra("ID_USUARIO", idTexto)
        }

        startActivity(intent)
    }



    // =========================
    // LIMPIAR CAMPOS
    // =========================
    private fun limpiarCampos() {

        binding.etId.setText("")
        binding.etNombre.setText("")
        binding.etEmail.setText("")
    }


    // =========================
    // MENSAJES
    // =========================
    private fun mostrarMensaje(mensaje: String) {

        Snackbar.make(binding.root, mensaje, Snackbar.LENGTH_LONG).show()
    }
}
