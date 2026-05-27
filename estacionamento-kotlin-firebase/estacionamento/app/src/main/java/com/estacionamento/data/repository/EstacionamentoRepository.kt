package com.estacionamento.data.repository

import com.estacionamento.data.model.Carro
import com.estacionamento.data.model.Estacionamento
import com.estacionamento.data.remote.FirestoreDataSource
import com.estacionamento.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EstacionamentoRepository @Inject constructor(
    private val dataSource: FirestoreDataSource,
    private val carroRepository: CarroRepository
) {
    fun observarEstacionamento(): Flow<Resource<Estacionamento>> =
        dataSource.observarEstacionamento()
            .map { Resource.Success(it) as Resource<Estacionamento> }
            .catch { emit(Resource.Error(it.message ?: "Erro desconhecido")) }

    /**
     * RF11: Adiciona carro; valida vaga disponível e placa não duplicada.
     */
    suspend fun adicionarCarro(carro: Carro, estacionamento: Estacionamento, vaga: Int): Resource<Unit> {
        val vagasDisponiveis = estacionamento.totalVagas - estacionamento.vagasOcupadas.size
        if (vagasDisponiveis <= 0) return Resource.Error("Estacionamento lotado")
        if (estacionamento.vagasOcupadas.containsKey(vaga.toString())) {
            return Resource.Error("Vaga $vaga já está ocupada")
        }
        return carroRepository.entrarNoEstacionamento(carro, vaga)
    }

    /**
     * RF12: Remove carro da lista ativa.
     */
    suspend fun removerCarro(carro: Carro): Resource<Unit> =
        carroRepository.sairDoEstacionamento(carro)

    /**
     * RF13: Busca carro por placa.
     */
    suspend fun buscarCarro(placa: String): Resource<Carro?> =
        carroRepository.buscarCarroPorPlaca(placa)

    /**
     * RF14: Verifica vagas disponíveis.
     */
    fun verificarDisponibilidade(estacionamento: Estacionamento): Int =
        estacionamento.totalVagas - estacionamento.vagasOcupadas.size

    /**
     * RF15: Lista pares (vaga, placa) do mapa vagasOcupadas.
     */
    fun exibirVagasECarros(estacionamento: Estacionamento): List<Pair<Int, String>> =
        estacionamento.vagasOcupadas.map { (vaga, placa) -> vaga.toInt() to placa }
            .sortedBy { it.first }

    suspend fun inicializar(totalVagas: Int, tarifa: Double): Resource<Unit> = try {
        dataSource.inicializarEstacionamento(totalVagas, tarifa)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Erro ao inicializar estacionamento")
    }
}
