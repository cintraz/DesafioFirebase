package com.estacionamento.data.repository

import com.estacionamento.data.model.Cliente
import com.estacionamento.data.remote.FirestoreDataSource
import com.estacionamento.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClienteRepository @Inject constructor(
    private val dataSource: FirestoreDataSource
) {
    fun observarClientes(): Flow<Resource<List<Cliente>>> =
        dataSource.observarClientes()
            .map { Resource.Success(it) as Resource<List<Cliente>> }
            .catch { emit(Resource.Error(it.message ?: "Erro desconhecido")) }

    suspend fun salvarCliente(cliente: Cliente): Resource<Unit> = try {
        dataSource.salvarCliente(cliente)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Erro ao salvar cliente")
    }
}
