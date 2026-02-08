package com.example.demo_sqlite.data.model

data class Usuario(
    val id: Int? = null,
    val nombre: String,
    val email: String
) {
    override fun toString(): String {
        return "ID: $id | Nombre: $nombre | Email: $email"
    }
}
