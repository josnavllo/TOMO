package com.example.proyecto_inter.ui.screens.search
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado sellado de la pantalla de búsqueda
sealed class SearchUiResult {
    data object Idle : SearchUiResult()          // Estado inicial, sin búsqueda
    data object Loading : SearchUiResult()        // Cargando resultados
    data class SuccessBooks(val books: List<Book>) : SearchUiResult()
    data class SuccessUsers(val users: List<com.example.proyecto_inter.domain.model.User>) : SearchUiResult()
    data class Error(val message: String) : SearchUiResult()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: BookRepository,
    private val userRepository: com.example.proyecto_inter.domain.repository.UserRepository
) : ViewModel() {

    // El texto que escribe el usuario en la barra de búsqueda
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Modo de búsqueda: Libros (0) o Usuarios (1)
    private val _searchMode = MutableStateFlow(0)
    val searchMode: StateFlow<Int> = _searchMode.asStateFlow()

    // Los resultados de la búsqueda (o los trending si no hay query)
    private val _searchResult = MutableStateFlow<SearchUiResult>(SearchUiResult.Idle)
    val searchResult: StateFlow<SearchUiResult> = _searchResult.asStateFlow()

    // Libros trending para la pantalla de inicio (sin búsqueda activa)
    private val _trendingBooks = MutableStateFlow<List<Book>>(emptyList())
    val trendingBooks: StateFlow<List<Book>> = _trendingBooks.asStateFlow()

    init {
        loadTrendingBooks()
        // Observar cambios en el campo de búsqueda con debounce para no spamear la API
        setupSearchDebounce()
    }

    private fun loadTrendingBooks() {
        viewModelScope.launch {
            _trendingBooks.value = try {
                repository.getTrendingBooks()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun setupSearchDebounce() {
        viewModelScope.launch {
            _query
                .debounce(1000) // Espera 1000ms para evitar rate-limits de la API de Google
                .filter { it.trim().length >= 3 } // No buscar cosas demasiado cortas
                .distinctUntilChanged()
                .collect { query ->
                    performSearch(query)
                }
        }
    }

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
        if (newQuery.isBlank()) {
            _searchResult.value = SearchUiResult.Idle
        }
    }

    fun onSearchModeChanged(newMode: Int) {
        _searchMode.value = newMode
        _searchResult.value = SearchUiResult.Idle
        if (_query.value.isNotBlank() && _query.value.trim().length >= 3) {
            performSearch(_query.value)
        }
    }

    fun performSearch(queryToSearch: String) {
        if (queryToSearch.isBlank()) {
            _searchResult.value = SearchUiResult.Idle
            return
        }

        _searchResult.value = SearchUiResult.Loading
        viewModelScope.launch {
            try {
                if (_searchMode.value == 0) {
                    val books = repository.searchBooks(queryToSearch)
                    // Mejora de relevancia: priorizar título exacto, luego si empieza por el query, luego si lo contiene, y finalmente por rating
                    val sorted = books.sortedWith(
                        compareByDescending<Book> { it.title.startsWith(queryToSearch, ignoreCase = true) }
                            .thenByDescending { it.ratingsCount }
                            .thenByDescending { it.title.contains(queryToSearch, ignoreCase = true) }
                            .thenByDescending { it.rating }
                    )
                    _searchResult.value = SearchUiResult.SuccessBooks(sorted)
                } else {
                    val users = userRepository.searchUsers(queryToSearch)
                    _searchResult.value = SearchUiResult.SuccessUsers(users)
                }
            } catch (e: Exception) {
                val errorMessage = if (e.message?.contains("Unable to resolve host") == true) {
                    "Sin conexión a Internet. Verifica tu red e inténtalo de nuevo."
                } else {
                    "Hubo un error al buscar: ${e.localizedMessage ?: "Desconocido"}"
                }
                _searchResult.value = SearchUiResult.Error(errorMessage)
            }
        }
    }
}

