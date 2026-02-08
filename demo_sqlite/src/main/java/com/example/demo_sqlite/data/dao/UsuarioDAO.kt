package com.example.demo_sqlite.data.dao

import com.example.demo_sqlite.data.model.Usuario

interface UsuarioDAO {

    fun insertarUsuario(usuario: Usuario): Long

    fun leerUsuarioPorId(id: Int): Usuario?

    fun leerUsuarios(): List<Usuario>

    fun actualizarUsuario(usuario: Usuario): Int

    fun borrarUsuario(id: Int): Int

    fun borrarTodosLosUsuarios(): Int
}
