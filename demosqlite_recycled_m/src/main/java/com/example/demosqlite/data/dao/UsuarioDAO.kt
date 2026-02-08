package com.example.demosqlite.data.dao

import com.example.demosqlite.data.model.Usuario

interface UsuarioDAO {
    fun insertarUsuario(usuario: Usuario): Long
    fun leerUsuarioPorId(id: Int): Usuario?
    fun leerUsuarios(): List<Usuario>
    fun actualizarUsuario(usuario: Usuario): Int
    fun borrarUsuario(id: Int): Int
    fun borrarTodosLosUsuarios(): Int
}