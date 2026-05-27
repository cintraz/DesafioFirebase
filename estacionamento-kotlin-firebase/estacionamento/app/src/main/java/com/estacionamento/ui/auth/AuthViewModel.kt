package com.estacionamento.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estacionamento.data.model.Cliente
import com.estacionamento.data.repository.ClienteRepository
import com.estacionamento.util.Resource
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<Resource<String>>(Resource.Loading)
    val authState: StateFlow<Resource<String>> = _authState

    fun login(email: String, senha: String) {
        if (email.isBlank() || senha.isBlank()) {
            _authState.value = Resource.Error("Preencha e-mail e senha")
            return
        }
        viewModelScope.launch {
            _authState.value = Resource.Loading
            try {
                val result = auth.signInWithEmailAndPassword(email, senha).await()
                _authState.value = Resource.Success(result.user?.uid ?: "")
            } catch (e: Exception) {
                _authState.value = Resource.Error(e.message ?: "Erro ao fazer login")
            }
        }
    }

    fun cadastrar(nome: String, email: String, senha: String, telefone: String) {
        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            _authState.value = Resource.Error("Preencha todos os campos obrigatórios")
            return
        }
        viewModelScope.launch {
            _authState.value = Resource.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email, senha).await()
                val uid = result.user?.uid ?: throw Exception("UID não gerado")

                // Cria documento do cliente no Firestore (RF02)
                val cliente = Cliente(
                    id = uid,
                    nome = nome,
                    telefone = telefone,
                    createdAt = Timestamp.now()
                )
                clienteRepository.salvarCliente(cliente)

                _authState.value = Resource.Success(uid)
            } catch (e: Exception) {
                _authState.value = Resource.Error(e.message ?: "Erro ao cadastrar")
            }
        }
    }

    fun logout() {
        auth.signOut()
    }

    fun usuarioLogado(): Boolean = auth.currentUser != null

    fun resetState() {
        _authState.value = Resource.Loading
    }
}
