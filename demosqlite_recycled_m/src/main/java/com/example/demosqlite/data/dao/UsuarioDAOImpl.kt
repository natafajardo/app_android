package com.example.demosqlite.data.dao

import android.content.ContentValues
import com.example.demosqlite.data.model.Usuario
import com.example.demosqlite.data.database.UsuariosSQLiteHelper

class UsuarioDAOImpl(private val dbHelper: UsuariosSQLiteHelper) : UsuarioDAO {

    override fun insertarUsuario(usuario: Usuario): Long {
        return dbHelper.writableDatabase.use { db ->
            val values = ContentValues().apply {
                put(UsuariosSQLiteHelper.COLUMN_NOMBRE, usuario.nombre)
                put(UsuariosSQLiteHelper.COLUMN_EMAIL, usuario.email)
            }
            db.insert(UsuariosSQLiteHelper.TABLE_NAME, null, values)
        }
    }

    override fun leerUsuarioPorId(id: Int): Usuario? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            UsuariosSQLiteHelper.TABLE_NAME,
            arrayOf(
                UsuariosSQLiteHelper.COLUMN_ID,
                UsuariosSQLiteHelper.COLUMN_NOMBRE,
                UsuariosSQLiteHelper.COLUMN_EMAIL
            ),
            "${UsuariosSQLiteHelper.COLUMN_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        var usuario: Usuario? = null
        if (cursor.moveToFirst()) {
            usuario = Usuario(
                id = cursor.getInt(0),
                nombre = cursor.getString(1),
                email = cursor.getString(2)
            )
        }
        cursor.close()
        db.close()
        return usuario
    }

    override fun leerUsuarios(): List<Usuario> {
        val listaUsuarios = mutableListOf<Usuario>()
        val db = dbHelper.readableDatabase
        val query =
            "SELECT * FROM ${UsuariosSQLiteHelper.TABLE_NAME} " + "ORDER BY ${UsuariosSQLiteHelper.COLUMN_ID}"
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val nombre = cursor.getString(1)
                val email = cursor.getString(2)
                listaUsuarios.add(Usuario(id, nombre, email))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return listaUsuarios
    }


    override fun actualizarUsuario(usuario: Usuario): Int {
        if (usuario.id == null) {
            return 0
        }

        if (!existeUsuario(usuario.id)) {
            return 0
        }
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(UsuariosSQLiteHelper.COLUMN_NOMBRE, usuario.nombre)
            put(UsuariosSQLiteHelper.COLUMN_EMAIL, usuario.email)
        }
        val clausulaWhere = "${UsuariosSQLiteHelper.COLUMN_ID} = ?"
        val whereArgs = arrayOf(usuario.id.toString())

        val filasActualizadas =
            db.update(UsuariosSQLiteHelper.TABLE_NAME, values, clausulaWhere, whereArgs)

        db.close()
        return filasActualizadas
    }

    override fun borrarUsuario(id: Int): Int {
        if (!existeUsuario(id)) {
            return 0
        }
        val db = dbHelper.writableDatabase
        val filasBorradas = db.delete(
            UsuariosSQLiteHelper.TABLE_NAME,
            "${UsuariosSQLiteHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filasBorradas
    }

    private fun existeUsuario(id: Int): Boolean {
        val db = dbHelper.readableDatabase
        val query =
            "SELECT ${UsuariosSQLiteHelper.COLUMN_ID} " + "FROM ${UsuariosSQLiteHelper.TABLE_NAME} " + "WHERE ${UsuariosSQLiteHelper.COLUMN_ID} = ?"
        val cursor = db.rawQuery(query, arrayOf(id.toString()))
        val existe = cursor.count > 0
        cursor.close()
        db.close()
        return existe
    }

    override fun borrarTodosLosUsuarios(): Int {
        val db = dbHelper.writableDatabase
        val filas = db.delete(UsuariosSQLiteHelper.TABLE_NAME, null, null)
        db.close()
        return filas
    }
}
