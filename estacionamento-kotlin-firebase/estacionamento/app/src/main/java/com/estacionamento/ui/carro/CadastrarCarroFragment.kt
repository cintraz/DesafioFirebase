package com.estacionamento.ui.carro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.estacionamento.databinding.FragmentCadastrarCarroBinding
import com.estacionamento.util.showSnackbar
import com.estacionamento.util.showToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CadastrarCarroFragment : Fragment() {

    private var _binding: FragmentCadastrarCarroBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CarroViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCadastrarCarroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.btnSalvar.setOnClickListener {
            val clienteSelecionado = viewModel.uiState.value.clientes
                .firstOrNull { it.nome == binding.spinnerCliente.selectedItem?.toString() }
            viewModel.cadastrarCarro(
                placa = binding.etPlaca.text.toString(),
                modelo = binding.etModelo.text.toString(),
                cor = binding.etCor.text.toString(),
                clienteId = clienteSelecionado?.id ?: ""
            )
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.progressBar.isVisible = state.isLoading

                // Popula spinner de clientes
                val nomes = state.clientes.map { it.nome }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nomes)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerCliente.adapter = adapter

                state.sucesso?.let {
                    showToast(it)
                    limparCampos()
                    viewModel.limparMensagens()
                }
                state.erro?.let {
                    binding.root.showSnackbar(it)
                    viewModel.limparMensagens()
                }
            }
        }
    }

    private fun limparCampos() {
        binding.etPlaca.text?.clear()
        binding.etModelo.text?.clear()
        binding.etCor.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
