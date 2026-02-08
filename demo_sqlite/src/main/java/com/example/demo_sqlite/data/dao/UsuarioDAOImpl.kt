package com.example.demo_sqlite.data.dao

import android.content.ContentValues
import com.example.demo_sqlite.data.model.Usuario
import com.example.demo_sqlite.data.database.UsuariosSQLiteHelper

class UsuarioDAOImpl(
    private val dbHelper: UsuariosSQLiteHelper
) : UsuarioDAO {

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
        return dbHelper.readableDatabase.use { db ->
            val cursor = db.query(
                UsuariosSQLiteHelper.TABLE_NAME,
                null,
                "${UsuariosSQLiteHelper.COLUMN_ID}=?",
                arrayOf(id.toString()),
                null,
                null,
                null
            )

            cursor.use {
                if (it.moveToFirst()) {
                    val nombre = it.getString(it.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_NOMBRE))
                    val email = it.getString(it.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_EMAIL))
                    return Usuario(id, nombre, email)
                }
            }
            null
        }
    }

    override fun leerUsuarios(): List<Usuario> {
        val lista = mutableListOf<Usuario>()

        dbHelper.readableDatabase.use { db ->
            val cursor = db.query(
                UsuariosSQLiteHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                null
            )

            cursor.use {
                while (it.moveToNext()) {
                    val id = it.getInt(it.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_ID))
                    val nombre = it.getString(it.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_NOMBRE))
                    val email = it.getString(it.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_EMAIL))
                    lista.add(Usuario(id, nombre, email))
                }
            }
        }

        return lista
    }

    override fun actualizarUsuario(usuario: Usuario): Int {
        return dbHelper.writableDatabase.use { db ->
            val values = ContentValues().apply {
                put(UsuariosSQLiteHelper.COLUMN_NOMBRE, usuario.nombre)
                put(UsuariosSQLiteHelper.COLUMN_EMAIL, usuario.email)
            }

            db.update(
                UsuariosSQLiteHelper.TABLE_NAME,
                values,
                "${UsuariosSQLiteHelper.COLUMN_ID}=?",
                arrayOf(usuario.id.toString())
            )
        }
    }

    override fun borrarUsuario(id: Int): Int {
        return dbHelper.writableDatabase.use { db ->
            db.delete(
                UsuariosSQLiteHelper.TABLE_NAME,
                "${UsuariosSQLiteHelper.COLUMN_ID}=?",
                arrayOf(id.toString())
            )
        }
    }

    override fun borrarTodosLosUsuarios(): Int {
        return dbHelper.writableDatabase.use { db ->
            db.delete(UsuariosSQLiteHelper.TABLE_NAME, null, null)
        }
    }
}
