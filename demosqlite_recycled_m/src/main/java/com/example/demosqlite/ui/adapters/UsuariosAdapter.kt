package com.example.demosqlite.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

import com.example.demosqlite.data.model.Usuario
import com.example.demosqlite.databinding.ItemUsuarioBinding

// Adapter conecta datos → RecyclerView
class UsuariosAdapter(
    private var lista: List<Usuario> = emptyList()
) : RecyclerView.Adapter<UsuariosAdapter.ViewHolder>() {


    // ===== VIEWHOLDER =====
    inner class ViewHolder(val binding: ItemUsuarioBinding)
        : RecyclerView.ViewHolder(binding.root)


    // ===== CREAR ITEM =====
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = ItemUsuarioBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }


    // ===== PINTAR DATOS =====
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val usuario = lista[position]

        holder.binding.tvId.text = usuario.id.toString()
        holder.binding.tvNombre.text = usuario.nombre
        holder.binding.tvEmail.text = usuario.email
    }


    override fun getItemCount(): Int = lista.size


    // ===== ACTUALIZAR LISTA =====
    fun actualizarLista(nuevaLista: List<Usuario>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
