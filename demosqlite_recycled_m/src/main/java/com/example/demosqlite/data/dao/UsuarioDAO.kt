package com.example.demosqlite.data.dao

import com.example.demosqlite.data.model.Usuario

interface UsuarioDAO {
    fun insertarUsuario(usuario: Usuario): Long
    fun leerUsuarioPorId(id: Int): Usuario?
    fun leerUsuarios(): List<Usuario>
    fun actualizarUsuario(usuario: Usuario): Int
    fun borrarUsuario(id: Int): Int
    fun borrarTodosLosUsuarios(): Int
    fun insertarUsuarioSiEmailNoExiste(usuario: Usuario): Long
    fun leerUsuarioPorEmail(email: String): Usuario?
    fun leerUsuariosOrdenadosPorNombre(): List<Usuario>
    fun buscarUsuarios(texto: String): List<Usuario>
    fun actualizarNombre(id: Int, nuevoNombre: String): Int
    fun actualizarEmailSiDisponible(id: Int, nuevoEmail: String): Boolean
    fun borrarUsuariosPorDominio(dominio: String): Int
    fun contarUsuarios(): Int
}