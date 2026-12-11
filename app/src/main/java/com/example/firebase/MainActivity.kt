package com.example.firebase

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.model.Persona
import com.example.firebase.ui.theme.FirebaseTheme
import com.google.firebase.crashlytics.FirebaseCrashlytics

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CrudScreen(contentPadding = innerPadding)
                }
            }
        }
    }
}

// --- Interface ---
@Composable
fun CrudScreen(
    contentPadding: PaddingValues,
    vm: PersonaViewModel = viewModel()
) {
    val context = LocalContext.current
    val personas by vm.personas.collectAsState()
    val error by vm.error.collectAsState()

    var nombre by rememberSaveable { mutableStateOf("") }
    var apellido by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var uidSeleccionado by rememberSaveable { mutableStateOf<String?>(null) }
    var intentoGuardar by rememberSaveable { mutableStateOf(false) }
    var confirmarEliminar by rememberSaveable { mutableStateOf(false) }

    fun mostrar(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    fun limpiar() {
        nombre = ""; apellido = ""; correo = ""; password = ""
        uidSeleccionado = null
        intentoGuardar = false
    }

    fun camposValidos(): Boolean {
        intentoGuardar = true
        return nombre.isNotBlank() && apellido.isNotBlank() &&
                correo.isNotBlank() && password.isNotBlank()
    }

    fun personaDelFormulario() = Persona(
        uid = uidSeleccionado ?: "",
        nombre = nombre.trim(),
        apellido = apellido.trim(),
        correo = correo.trim(),
        password = password.trim()
    )

    LaunchedEffect(error) {
        error?.let { mostrar(it); vm.limpiarError() }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar") },
            text = { Text("¿Eliminar a $nombre $apellido?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarEliminar = false
                    vm.eliminar(uidSeleccionado ?: "") { mostrar(it) }
                    limpiar()
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") }
            }
        )
    }

    val editando = uidSeleccionado != null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                if (editando) "Editar persona" else "Nueva persona",
                style = MaterialTheme.typography.headlineSmall
            )
        }
        item {
            Campo("Nombre", nombre, intentoGuardar) { nombre = it }
        }
        item {
            Campo("Apellidos", apellido, intentoGuardar) { apellido = it }
        }
        item {
            Campo("Correo", correo, intentoGuardar, KeyboardType.Email) { correo = it }
        }
        item {
            Campo("Password", password, intentoGuardar, KeyboardType.Password, esPassword = true) {
                password = it
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!editando) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (camposValidos()) {
                                vm.insertar(personaDelFormulario()) { mostrar(it) }
                                limpiar()
                            }
                        }
                    ) { Text("Agregar") }
                } else {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (camposValidos()) {
                                vm.actualizar(personaDelFormulario()) { mostrar(it) }
                                limpiar()
                            }
                        }
                    ) { Text("Actualizar") }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { confirmarEliminar = true }
                    ) { Text("Eliminar") }
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { limpiar() }
                ) { Text("Limpiar") }
            }
        }

        // --- Listas ---
        item {
            Text(
                "Lista de personas (${personas.size})",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        if (personas.isEmpty()) {
            item { Text("No hay registros todavía.") }
        }
        items(personas, key = { it.uid }) { p ->
            val seleccionada = p.uid == uidSeleccionado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        uidSeleccionado = p.uid
                        nombre = p.nombre
                        apellido = p.apellido
                        correo = p.correo
                        password = p.password
                        intentoGuardar = false
                    },
                colors = if (seleccionada)
                    CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                else CardDefaults.cardColors()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("${p.nombre} ${p.apellido}", style = MaterialTheme.typography.titleMedium)
                    Text(p.correo, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        val carrito=0
        item {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                onClick = {
                    FirebaseCrashlytics.getInstance().log("Mensaje para Firebase")
                    FirebaseCrashlytics.getInstance().setCustomKey("Carrito","$carrito")

                    throw RuntimeException("Fallo de prueba para Firebase Crashlytics")
                }
            ) { Text("Forzar crash") }
        }
    }
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    validar: Boolean,
    tipo: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    onChange: (String) -> Unit
) {
    val vacio = validar && valor.isBlank()
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = vacio,
        supportingText = if (vacio) ({ Text("Requerido") }) else null,
        keyboardOptions = KeyboardOptions(keyboardType = tipo),
        visualTransformation = if (esPassword) PasswordVisualTransformation()
        else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth()
    )
}
