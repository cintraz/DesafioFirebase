package com.estacionamento.data.repository

import com.estacionamento.data.model.Carro
import com.estacionamento.data.remote.FirestoreDataSource
import com.estacionamento.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil

@Singleton
class CarroRepository @Inject constructor(
    private val dataSource: FirestoreDataSource
) {
    fun observarCarrosEstacionados(): Flow<Resource<List<Carro>>> =
        dataSource.observarCarrosEstacionados()
            .map { Resource.Success(it) as Resource<List<Carro>> }
            .catch { emit(Resource.Error(it.message ?: "Erro desconhecido")) }

    fun observarTodosCarros(): Flow<Resource<List<Carro>>> =
        dataSource.observarTodosCarros()
            .map { Resource.Success(it) as Resource<List<Carro>> }
            .catch { emit(Resource.Error(it.message ?: "Erro desconhecido")) }

    suspend fun salvarCarro(carro: Carro): Resource<String> = try {
        // Valida placa duplicada
        val existente = dataSource.buscarCarroPorPlaca(carro.placa)
        if (existente != null && existente.id != carro.id) {
            Resource.Error("Placa ${carro.placa} já cadastrada")
        } else {
            val id = dataSource.salvarCarro(carro)
            Resource.Success(id)
        }
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Erro ao salvar carro")
    }

    suspend fun buscarCarroPorPlaca(placa: String): Resource<Carro?> = try {
        Resource.Success(dataSource.buscarCarroPorPlaca(placa))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Erro ao buscar carro")
    }

    suspend fun entrarNoEstacionamento(carro: Carro, vaga: Int): Resource<Unit> = try {
        dataSource.entrarNoEstacionamento(carro.id, vaga, carro.placa)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Erro ao registrar entrada")
    }

    suspend fun sairDoEstacionamento(carro: Carro): Resource<Unit> = try {
        val vaga = carro.vagaAtual ?: return Resource.Error("Carro não está em nenhuma vaga")
        dataSource.sairDoEstacionamento(carro.id, vaga)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Erro ao registrar saída")
    }

    /**
     * Calcula o custo: (horaSaida - horaEntrada) em horas, arredondado para cima × tarifa
     */
    fun calcularCustoEstacionamento(carro: Carro, tarifa: Double): Resource<Double> {
        val entrada = carro.horaEntrada?.toDate()?.time
            ?: return Resource.Error("Hora de entrada não registrada")
        val saida = carro.horaSaida?.toDate()?.time
            ?: return Resource.Error("Hora de saída não registrada")

        val diffMs = saida - entrada
        val diffHoras = ceil(diffMs.toDouble() / TimeUnit.HOURS.toMillis(1))
        return Resource.Success(diffHoras * tarifa)
    }
}
