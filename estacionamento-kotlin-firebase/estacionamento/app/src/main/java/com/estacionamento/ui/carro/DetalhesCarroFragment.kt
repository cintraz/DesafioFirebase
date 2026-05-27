package com.estacionamento.ui.carro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.estacionamento.data.model.StatusCarro
import com.estacionamento.databinding.FragmentDetalhesCarroBinding
import com.estacionamento.util.showSnackbar
import com.estacionamento.util.toBRL
import com.estacionamento.util.toFormattedString
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetalhesCarroFragment : Fragment() {

    private var _binding: FragmentDetalhesCarroBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CarroViewModel by viewModels()
    private val args: DetalhesCarroFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetalhesCarroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                val carro = state.carros.firstOrNull { it.id == args.carroId } ?: return@collect
                val cliente = state.clientes.firstOrNull { it.id == carro.clienteId }

                binding.tvPlaca.text = carro.placa
                binding.tvModelo.text = carro.modelo
                binding.tvCor.text = carro.cor
                binding.tvCliente.text = cliente?.nome ?: "—"
                binding.tvStatus.text = carro.status.name
                binding.tvHoraEntrada.text = carro.horaEntrada?.toFormattedString() ?: "—"
                binding.tvHoraSaida.text = carro.horaSaida?.toFormattedString() ?: "—"
                binding.tvVaga.text = carro.vagaAtual?.toString() ?: "—"

                val estacionado = carro.status == StatusCarro.ESTACIONADO
                binding.btnEntrada.isEnabled = !estacionado
                binding.btnSaida.isEnabled = estacionado
                binding.btnCalcularCusto.isEnabled = !estacionado && carro.horaSaida != null

                binding.btnEntrada.setOnClickListener {
                    val vaga = binding.etVaga.text.toString().toIntOrNull()
                    if (vaga == null) {
                        binding.root.showSnackbar("Informe um número de vaga válido")
                        return@setOnClickListener
                    }
                    viewModel.registrarEntrada(carro, vaga)
                }

                binding.btnSaida.setOnClickListener { viewModel.registrarSaida(carro) }

                binding.btnCalcularCusto.setOnClickListener { viewModel.calcularCusto(carro) }

                state.custoCalculado?.let {
                    binding.tvCusto.isVisible = true
                    binding.tvCusto.text = "Custo total: ${it.toBRL()}"
                }

                state.sucesso?.let {
                    binding.root.showSnackbar(it)
                    viewModel.limparMensagens()
                }
                state.erro?.let {
                    binding.root.showSnackbar(it)
                    viewModel.limparMensagens()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
