package com.example.demo_sqlite.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.demo_sqlite.data.dao.UsuarioDAO
import com.example.demo_sqlite.data.dao.UsuarioDAOImpl
import com.example.demo_sqlite.data.database.UsuariosSQLiteHelper
import com.example.demo_sqlite.data.model.Usuario
import com.example.demo_sqlite.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var usuarioDAO: UsuarioDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dbHelper = UsuariosSQLiteHelper(applicationContext)
        usuarioDAO = UsuarioDAOImpl(dbHelper)

        configurarListeners()
    }

    private fun configurarListeners() {
        binding.btnInsertar.setOnClickListener { manejarInsercion() }
        binding.btnActualizar.setOnClickListener { manejarActualizacion() }
        binding.btnEliminar.setOnClickListener { manejarEliminacion() }
        binding.btnConsultar.setOnClickListener { manejarConsulta() }
    }

    private fun manejarInsercion() {
        val nombre = binding.etUsername.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()

        if (nombre.isEmpty() || email.isEmpty()) {
            mostrarMensaje("Por favor, completa los campos nombre y email")
            return
        }

        val nuevoUsuario = Usuario(nombre = nombre, email = email)
        val idGenerado = usuarioDAO.insertarUsuario(nuevoUsuario)

        if (idGenerado != -1L) {
            mostrarMensaje("Usuario insertado con ID: $idGenerado")
            limpiarCampos()
        } else {
            mostrarMensaje("Error al insertar usuario")
        }
    }

    private fun manejarActualizacion() {
        val idTexto = binding.etId.text.toString().trim()
        val nombre = binding.etUsername.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()

        if (idTexto.isEmpty()) {
            mostrarMensaje("Introduce un ID para actualizar")
            return
        }

        if (nombre.isEmpty() || email.isEmpty()) {
            mostrarMensaje("Nombre y email no pueden estar vacíos")
            return
        }

        val usuario = Usuario(idTexto.toInt(), nombre, email)
        val filas = usuarioDAO.actualizarUsuario(usuario)

        if (filas == 1) {
            mostrarMensaje("Usuario actualizado correctamente")
            limpiarCampos()
        } else {
            mostrarMensaje("No se encontró el usuario con ID $idTexto")
        }
    }

    private fun manejarEliminacion() {
        val idTexto = binding.etId.text.toString().trim()

        if (idTexto.isEmpty()) {
            mostrarMensaje("Introduce un ID para eliminar")
            return
        }

        val filas = usuarioDAO.borrarUsuario(idTexto.toInt())

        if (filas == 1) {
            mostrarMensaje("Usuario eliminado")
            limpiarCampos()
        } else {
            mostrarMensaje("No existe un usuario con ese ID")
        }
    }

    private fun manejarConsulta() {
        val idTexto = binding.etId.text.toString().trim()

        if (idTexto.isEmpty()) {
            val lista = usuarioDAO.leerUsuarios()
            binding.tvContenidoTabla.text =
                if (lista.isEmpty()) "Tabla vacía"
                else lista.joinToString("\n")
            return
        }

        val usuario = usuarioDAO.leerUsuarioPorId(idTexto.toInt())

        if (usuario != null) {
            binding.tvContenidoTabla.text = usuario.toString()
            binding.etUsername.setText(usuario.nombre)
            binding.etEmail.setText(usuario.email)
        } else {
            mostrarMensaje("No existe un usuario con ese ID")
        }
    }

    private fun limpiarCampos() {
        binding.etId.setText("")
        binding.etUsername.setText("")
        binding.etEmail.setText("")
    }

    private fun mostrarMensaje(mensaje: String) {
        Snackbar.make(binding.root, mensaje, Snackbar.LENGTH_LONG).show()
    }
}