package com.example.proyecto_inter.ui.screens.book
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_inter.domain.model.Book
import com.example.proyecto_inter.domain.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AddBookViewModel @Inject constructor(
    private val repository: BookRepository // ¡Hilt nos inyecta el repositorio mágico aquí!
) : ViewModel() {

    fun saveBook(book: Book, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        // Lanzamos la tarea en segundo plano (IO) para no bloquear la pantalla
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // OJO AQUÍ: Si tu método en el repositorio/DAO se llama 'insert'
                // o 'insertBook', cambia la palabra 'create' por la tuya.
                repository.create(book)

                // Volvemos al hilo principal para actualizar la UI
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e)
                }
            }
        }
    }
}
