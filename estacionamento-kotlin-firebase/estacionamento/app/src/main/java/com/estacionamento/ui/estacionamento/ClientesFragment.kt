package com.estacionamento.ui.estacionamento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.estacionamento.databinding.FragmentClientesBinding
import com.estacionamento.ui.carro.CarroViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ClientesFragment : Fragment() {

    private var _binding: FragmentClientesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CarroViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentClientesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ClientesAdapter()
        binding.rvClientes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvClientes.adapter = adapter

        binding.fabAddCliente.setOnClickListener { mostrarDialogNovoCliente() }

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                adapter.submitList(state.clientes)
            }
        }
    }

    private fun mostrarDialogNovoCliente() {
        // Dialog simples para adicionar cliente
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(com.estacionamento.R.layout.dialog_novo_cliente, null)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Novo Cliente")
            .setView(dialogView)
            .setPositiveButton("Salvar") { _, _ ->
                val nome = dialogView.findViewById<TextInputEditText>(com.estacionamento.R.id.etNomeDialog).text.toString()
                val telefone = dialogView.findViewById<TextInputEditText>(com.estacionamento.R.id.etTelefoneDialog).text.toString()
                if (nome.isNotBlank()) {
                    // Salvar via ViewModel — adicionar método salvarCliente no CarroViewModel se necessário
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
