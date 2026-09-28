package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
) : ViewModel() {

    private val _usuarioState = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioState: StateFlow<UsuarioEntity?> = _usuarioState.asStateFlow()

    fun carregarUsuario(usuarioId: String) {
        viewModelScope.launch {
            _usuarioState.value = usuarioRepository.buscarUsuario(usuarioId)
        }
    }

    fun salvarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioRepository.salvarUsuarioLocal(usuario)
            _usuarioState.value = usuario
        }
    }

    fun atualizarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioRepository.atualizarUsuarioLocal(usuario)
            _usuarioState.value = usuario
        }
    }

    fun excluirUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioRepository.excluirUsuarioLocal(usuario)
            _usuarioState.value = null
        }
    }
}
