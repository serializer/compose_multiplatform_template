package dev.serializer.template.cmp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.serializer.template.cmp.data.remote.ApiService
import dev.serializer.template.cmp.data.remote.model.PostDto
import dev.serializer.template.cmp.data.repository.UserRepository
import dev.serializer.template.cmp.domain.model.User
import dev.serializer.template.cmp.util.currentTimeMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val posts: List<PostDto> = emptyList(),
    val error: String? = null
)

class HomeViewModel(
    private val userRepository: UserRepository,
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // Load posts from API using Result
            apiService.getPosts()
                .onSuccess { posts ->
                    _uiState.update { it.copy(posts = posts.take(10)) }
                }
                .onError { exception ->
                    _uiState.update { it.copy(error = exception.message) }
                }

            // Load users from database
            userRepository.getAllUsers().collect { users ->
                _uiState.update { it.copy(users = users, isLoading = false) }
            }
        }
    }

    fun addUser(name: String, email: String) {
        viewModelScope.launch {
            userRepository.insertUser(
                User(name = name, email = email, createdAt = currentTimeMillis())
            )
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            userRepository.deleteUser(user)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
