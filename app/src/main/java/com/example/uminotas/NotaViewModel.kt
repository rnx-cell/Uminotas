package com.example.uminotas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class NotaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).notaDao()

    // Exponer todas las notas como Flow para que Compose pueda reaccionar
    val todasLasNotas: Flow<List<Nota>> = dao.getAllNotas()

    // Función para insertar una nueva nota
    fun insertarNota(nota: Nota) {
        viewModelScope.launch {
            dao.insertar(nota)
        }
    }

    fun eliminarNota(nota: Nota) {
        viewModelScope.launch {
            dao.eliminar(nota)
        }
    }

}
