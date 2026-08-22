package com.example.proyecto_inter.ui.screens.lists
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.data.local.dao.BookDao
import com.example.proyecto_inter.data.local.dao.ReadingChallengeDao
import com.example.proyecto_inter.data.local.entities.ListBookEntity
import com.example.proyecto_inter.data.local.mapper.toDomain
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.model.UserList
import com.example.proyecto_inter.domain.repository.UserListRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

import com.example.proyecto_inter.ui.screens.lists.BookStatus
/** Qué lista default tiene el libro actualmente (null = sin guardar) */
enum class BookStatus { NONE, WANT, READING, READ, DNF }

data class AddToListUiState(
    val currentStatus: BookStatus = BookStatus.NONE,
    val userLists: List<UserList> = emptyList(),
    val listsWithBook: Set<String> = emptySet(),
    val saveMessage: String? = null,
    /** Evento de navegación a ReviewScreen: bookId + targetListId */
    val navigateToReview: Pair<String, String>? = null
)

@HiltViewModel
class AddToListViewModel @Inject constructor(
    private val userListRepository: UserListRepository,
    private val challengeDao: ReadingChallengeDao,
    private val bookDao: BookDao,
    private val auth: FirebaseAuth
) : ViewModel() {

    val currentUserId: String get() = auth.currentUser?.uid ?: "user_default"
    private val readListId: String    get() = "${currentUserId}_read"
    private val readingListId: String get() = "${currentUserId}_reading"
    private val wantListId: String    get() = "${currentUserId}_want"
    private val dnfListId: String     get() = "${currentUserId}_dnf"

    private val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    private val _uiState = MutableStateFlow(AddToListUiState())
    val uiState: StateFlow<AddToListUiState> = _uiState.asStateFlow()

    // ── Carga del estado actual del libro ─────────────────────────────────────

    fun loadForBook(bookId: String) {
        viewModelScope.launch {
            try {
                userListRepository.seedDefaultListsIfNeeded(currentUserId)
                val lists = userListRepository.getListsForUser(currentUserId)
                val withBook = userListRepository.getListsContainingBook(currentUserId, bookId)
                val withBookIds = withBook.map { it.id }.toSet()

                val status = when {
                    readListId    in withBookIds -> BookStatus.READ
                    readingListId in withBookIds -> BookStatus.READING
                    wantListId    in withBookIds -> BookStatus.WANT
                    dnfListId     in withBookIds -> BookStatus.DNF
                    else                         -> BookStatus.NONE
                }

                _uiState.value = AddToListUiState(
                    currentStatus = status,
                    userLists = lists,
                    listsWithBook = withBookIds
                )
            } catch (e: Exception) {
                _uiState.value = AddToListUiState()
            }
        }
    }

    // ── Transiciones de estado ────────────────────────────────────────────────

    /**
     * Cambia el estado del libro según la acción del usuario.
     * - WANT / READING → añade directamente
     * - READ (y futuras listas no-want, no-reading) → emite evento para ir a ReviewScreen
     * - DNF → mueve directamente sin reseña
     * - NONE → elimina de todas las listas
     */
    fun setBookStatus(bookId: String, newStatus: BookStatus) {
        viewModelScope.launch {
            try {
                val targetListId = when (newStatus) {
                    BookStatus.WANT    -> wantListId
                    BookStatus.READING -> readingListId
                    BookStatus.READ    -> readListId
                    BookStatus.DNF     -> dnfListId
                    BookStatus.NONE    -> null
                }

                if (newStatus == BookStatus.NONE) {
                    // Eliminar de todas las listas
                    removeFromAllLists(bookId)
                    _uiState.value = _uiState.value.copy(
                        currentStatus = BookStatus.NONE,
                        listsWithBook = emptySet(),
                        saveMessage = "Libro eliminado de tu biblioteca"
                    )
                    return@launch
                }

                // Asegurarnos de que el libro está en BD
                ensureBookSaved(bookId)

                // Si es READ → ir a ReviewScreen en lugar de añadir directamente
                if (newStatus == BookStatus.READ) {
                    _uiState.value = _uiState.value.copy(
                        navigateToReview = Pair(bookId, readListId)
                    )
                    return@launch
                }

                // Para WANT, READING, DNF → mover directamente
                moveToDefaultList(bookId, targetListId!!)

                // Si va a DNF desde READING → ajustar reto (quitar el libro del progreso si se contó)
                if (newStatus == BookStatus.DNF) {
                    adjustChallenge(-1)
                }
                // Si va a READING → no incrementamos reto aún (se incrementa al pasar a READ desde ReviewScreen)

                _uiState.value = _uiState.value.copy(currentStatus = newStatus,
                    saveMessage = statusMessage(newStatus))
                loadForBook(bookId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(saveMessage = "Error: ${e.message}")
            }
        }
    }

    private suspend fun moveToDefaultList(bookId: String, targetListId: String) {
        val allLists = userListRepository.getListsForUser(currentUserId)
        val defaultListIds = allLists.filter { it.isDefault }.map { it.id }
        // Eliminar de todas las default excepto la destino
        for (listId in defaultListIds) {
            if (listId != targetListId) {
                userListRepository.removeBookFromList(currentUserId, listId, bookId)
            }
        }
        userListRepository.addBookToList(currentUserId, targetListId, bookId)
    }

    private suspend fun removeFromAllLists(bookId: String) {
        val allLists = userListRepository.getListsForUser(currentUserId)
        for (list in allLists) {
            userListRepository.removeBookFromList(currentUserId, list.id, bookId)
        }
    }

    private suspend fun ensureBookSaved(bookId: String) {
        // El libro ya debería estar en books_table si vino de la búsqueda/detalle
        // En caso contrario, no hacemos nada (el ID viene de la pantalla de detalle)
    }

    /** Ajusta +1 / -1 el contador del reto activo del año actual */
    suspend fun adjustChallenge(delta: Int) {
        try {
            val challenge = challengeDao.getChallengeByUserIdAndYear(currentUserId, currentYear)
                ?: return
            val newVal = (challenge.completedBooks + delta)
                .coerceAtLeast(0)
                .coerceAtMost(challenge.targetBooks)
            challengeDao.updateCompleted(challenge.id, newVal)
        } catch (_: Exception) { }
    }

    fun clearNavigateToReview() {
        _uiState.value = _uiState.value.copy(navigateToReview = null)
    }

    fun clearMessage() { _uiState.value = _uiState.value.copy(saveMessage = null) }

    private fun statusMessage(status: BookStatus) = when (status) {
        BookStatus.WANT    -> "Añadido a Pendientes"
        BookStatus.READING -> "Empezando a leer"
        BookStatus.READ    -> "Marcado como leído"
        BookStatus.DNF     -> "Marcado como Abandonado"
        BookStatus.NONE    -> "Eliminado de la biblioteca"
    }
}

