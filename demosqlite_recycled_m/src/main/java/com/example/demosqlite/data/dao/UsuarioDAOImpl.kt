package com.example.demosqlite.data.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.demosqlite.data.model.Usuario
import com.example.demosqlite.data.database.UsuariosSQLiteHelper

class UsuarioDAOImpl(private val dbHelper: UsuariosSQLiteHelper) : UsuarioDAO {


    //CRUD BÁSICO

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
            null, null, null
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
        val query = "SELECT * FROM ${UsuariosSQLiteHelper.TABLE_NAME} ORDER BY ${UsuariosSQLiteHelper.COLUMN_ID}"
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
        if (usuario.id == null || !existeUsuario(usuario.id!!)) return 0
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(UsuariosSQLiteHelper.COLUMN_NOMBRE, usuario.nombre)
            put(UsuariosSQLiteHelper.COLUMN_EMAIL, usuario.email)
        }
        val filas = db.update(
            UsuariosSQLiteHelper.TABLE_NAME,
            values,
            "${UsuariosSQLiteHelper.COLUMN_ID} = ?",
            arrayOf(usuario.id.toString())
        )
        db.close()
        return filas
    }

    override fun borrarUsuario(id: Int): Int {
        if (!existeUsuario(id)) return 0
        val db = dbHelper.writableDatabase
        val filas = db.delete(
            UsuariosSQLiteHelper.TABLE_NAME,
            "${UsuariosSQLiteHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filas
    }

    private fun existeUsuario(id: Int): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT ${UsuariosSQLiteHelper.COLUMN_ID} FROM ${UsuariosSQLiteHelper.TABLE_NAME} WHERE ${UsuariosSQLiteHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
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


    // NUEVAS FUNCIONES



    override fun insertarUsuarioSiEmailNoExiste(usuario: Usuario): Long {
        // Existe email?
        if (existeEmail(usuario.email)) return -1L // Ya existe ERROR

        // Insertar si NO existe
        return insertarUsuario(usuario) // Reusa función básica
    }


    override fun leerUsuarioPorEmail(email: String): Usuario? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            UsuariosSQLiteHelper.TABLE_NAME,
            null, // Todas columnas
            "${UsuariosSQLiteHelper.COLUMN_EMAIL} = ?",
            arrayOf(email),
            null, null, null
        )
        var usuario: Usuario? = null
        if (cursor.moveToFirst()) {
            usuario = Usuario(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_ID)),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_NOMBRE)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(UsuariosSQLiteHelper.COLUMN_EMAIL))
            )
        }
        cursor.close()
        db.close()
        return usuario
    }


    override fun leerUsuariosOrdenadosPorNombre(): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        val db = dbHelper.readableDatabase
        val query = """
            SELECT * FROM ${UsuariosSQLiteHelper.TABLE_NAME} 
            ORDER BY ${UsuariosSQLiteHelper.COLUMN_NOMBRE} ASC
        """.trimIndent()
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val nombre = cursor.getString(1)
                val email = cursor.getString(2)
                lista.add(Usuario(id, nombre, email))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }


    override fun buscarUsuarios(texto: String): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        val db = dbHelper.readableDatabase
        val query = """
            SELECT * FROM ${UsuariosSQLiteHelper.TABLE_NAME} 
            WHERE ${UsuariosSQLiteHelper.COLUMN_NOMBRE} LIKE ? 
            OR ${UsuariosSQLiteHelper.COLUMN_EMAIL} LIKE ?
            ORDER BY ${UsuariosSQLiteHelper.COLUMN_NOMBRE}
        """.trimIndent()
        val searchPattern = "%$texto%"
        val cursor = db.rawQuery(query, arrayOf(searchPattern, searchPattern))
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val nombre = cursor.getString(1)
                val email = cursor.getString(2)
                lista.add(Usuario(id, nombre, email))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }


    override fun actualizarNombre(id: Int, nuevoNombre: String): Int {
        if (!existeUsuario(id)) return 0
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(UsuariosSQLiteHelper.COLUMN_NOMBRE, nuevoNombre)

        }
        val filas = db.update(
            UsuariosSQLiteHelper.TABLE_NAME,
            values,
            "${UsuariosSQLiteHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filas
    }


    override fun actualizarEmailSiDisponible(id: Int, nuevoEmail: String): Boolean {
        //  Email usado por OTRO usuario?
        if (existeEmailEnOtroUsuario(id, nuevoEmail)) return false

        // Actualizar
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(UsuariosSQLiteHelper.COLUMN_EMAIL, nuevoEmail)
        }
        val filas = db.update(
            UsuariosSQLiteHelper.TABLE_NAME,
            values,
            "${UsuariosSQLiteHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filas > 0
    }


    override fun borrarUsuariosPorDominio(dominio: String): Int {
        val db = dbHelper.writableDatabase
        val dominioPattern = "%@$dominio" // usuario@dominio.com
        val filas = db.delete(
            UsuariosSQLiteHelper.TABLE_NAME,
            "${UsuariosSQLiteHelper.COLUMN_EMAIL} LIKE ?",
            arrayOf(dominioPattern)
        )
        db.close()
        return filas
    }


    override fun contarUsuarios(): Int {
        val db = dbHelper.readableDatabase
        val query = "SELECT COUNT(*) FROM ${UsuariosSQLiteHelper.TABLE_NAME}"
        val cursor = db.rawQuery(query, null)
        var total = 0
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return total
    }


    // FUNCIONES AUXILIARES

    private fun existeEmail(email: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT ${UsuariosSQLiteHelper.COLUMN_ID} FROM ${UsuariosSQLiteHelper.TABLE_NAME} WHERE ${UsuariosSQLiteHelper.COLUMN_EMAIL} = ?",
            arrayOf(email)
        )
        val existe = cursor.count > 0
        cursor.close()
        db.close()
        return existe
    }

    private fun existeEmailEnOtroUsuario(id: Int, email: String): Boolean {
        val db = dbHelper.readableDatabase
        val query = """
            SELECT ${UsuariosSQLiteHelper.COLUMN_ID} 
            FROM ${UsuariosSQLiteHelper.TABLE_NAME} 
            WHERE ${UsuariosSQLiteHelper.COLUMN_EMAIL} = ? 
            AND ${UsuariosSQLiteHelper.COLUMN_ID} != ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(email, id.toString()))
        val existeOtro = cursor.count > 0
        cursor.close()
        db.close()
        return existeOtro
    }
}
