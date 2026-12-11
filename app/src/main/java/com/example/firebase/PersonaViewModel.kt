package com.example.firebase

import androidx.lifecycle.ViewModel
import com.example.firebase.model.Persona
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Toda la lógica del CRUD contra Firebase Realtime Database.
 * La pantalla solo observa [personas] y llama a insertar / actualizar / eliminar.
 */
class PersonaViewModel : ViewModel() {

    // --- Configurar Firebase: referencia al nodo "Persona" ---
    private val ref = FirebaseDatabase.getInstance().getReference("Persona")

    private val _personas = MutableStateFlow<List<Persona>>(emptyList())
    val personas: StateFlow<List<Persona>> = _personas.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // --- Listas: escucha en tiempo real ---
    private val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            // Se reemplaza la lista completa cada vez, así también se vacía
            // correctamente cuando se borra el último registro.
            _personas.value = snapshot.children.mapNotNull { it.getValue(Persona::class.java) }
        }

        override fun onCancelled(error: DatabaseError) {
            _error.value = "No se pudo leer la base: ${error.message}"
        }
    }

    init {
        ref.addValueEventListener(listener)
    }

    override fun onCleared() {
        ref.removeEventListener(listener)
        super.onCleared()
    }

    fun limpiarError() {
        _error.value = null
    }

    // --- Insertar datos ---
    fun insertar(persona: Persona, onResultado: (String) -> Unit) {
        val id = ref.push().key ?: UUID.randomUUID().toString()
        ref.child(id).setValue(persona.copy(uid = id))
            .addOnSuccessListener { onResultado("Agregado") }
            .addOnFailureListener { onResultado("Error al agregar: ${it.message}") }
    }

    // --- Actualizar ---
    fun actualizar(persona: Persona, onResultado: (String) -> Unit) {
        if (persona.uid.isBlank()) {
            onResultado("Selecciona una persona de la lista")
            return
        }
        ref.child(persona.uid).setValue(persona)
            .addOnSuccessListener { onResultado("Actualizado") }
            .addOnFailureListener { onResultado("Error al actualizar: ${it.message}") }
    }

    // --- Eliminar ---
    fun eliminar(uid: String, onResultado: (String) -> Unit) {
        if (uid.isBlank()) {
            onResultado("Selecciona una persona de la lista")
            return
        }
        ref.child(uid).removeValue()
            .addOnSuccessListener { onResultado("Eliminado") }
            .addOnFailureListener { onResultado("Error al eliminar: ${it.message}") }
    }
}
