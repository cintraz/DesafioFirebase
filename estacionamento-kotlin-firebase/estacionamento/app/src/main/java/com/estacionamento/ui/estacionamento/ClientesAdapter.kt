package com.estacionamento.ui.estacionamento

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.estacionamento.data.model.Cliente
import com.estacionamento.databinding.ItemClienteBinding

class ClientesAdapter : ListAdapter<Cliente, ClientesAdapter.ClienteViewHolder>(DiffCallback) {

    inner class ClienteViewHolder(private val binding: ItemClienteBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(cliente: Cliente) {
            binding.tvNomeCliente.text = cliente.nome
            binding.tvTelefoneCliente.text = cliente.telefone
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val binding = ItemClienteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ClienteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Cliente>() {
        override fun areItemsTheSame(old: Cliente, new: Cliente) = old.id == new.id
        override fun areContentsTheSame(old: Cliente, new: Cliente) = old == new
    }
}
