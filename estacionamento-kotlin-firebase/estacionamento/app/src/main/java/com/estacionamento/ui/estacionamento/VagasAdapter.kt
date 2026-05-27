package com.estacionamento.ui.estacionamento

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.estacionamento.R
import com.estacionamento.databinding.ItemVagaBinding

data class VagaItem(val vaga: Int, val placa: String?, val ocupada: Boolean)

class VagasAdapter(
    private val onVagaClick: (placa: String) -> Unit
) : ListAdapter<VagaItem, VagasAdapter.VagaViewHolder>(DiffCallback) {

    inner class VagaViewHolder(private val binding: ItemVagaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: VagaItem) {
            binding.tvVaga.text = "Vaga ${item.vaga}"
            binding.tvPlaca.text = item.placa ?: "Livre"

            val bgColor = if (item.ocupada) R.color.vaga_ocupada else R.color.vaga_livre
            binding.root.setBackgroundColor(ContextCompat.getColor(binding.root.context, bgColor))

            if (item.ocupada && item.placa != null) {
                binding.root.setOnClickListener { onVagaClick(item.placa) }
            } else {
                binding.root.setOnClickListener(null)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VagaViewHolder {
        val binding = ItemVagaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VagaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VagaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<VagaItem>() {
        override fun areItemsTheSame(old: VagaItem, new: VagaItem) = old.vaga == new.vaga
        override fun areContentsTheSame(old: VagaItem, new: VagaItem) = old == new
    }
}
