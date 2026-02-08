package com.example.demosqlite.data.model

class Usuario( val id: Int? = null, val nombre: String, val email: String){
    override fun toString(): String {
        return "ID: $id | Nombre: $nombre | Email: $email"
    }
}