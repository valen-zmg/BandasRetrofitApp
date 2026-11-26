package com.example.bandasretrofit.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.bandasretrofit.data.*
import com.example.bandasretrofit.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistaFormDialog(
    bandas: List<BandaDTO>,
    initial: ArtistaDTO?,
    onDismiss: () -> Unit,
    onSaved: (ArtistaDTO) -> Unit
) {
    val api = RetrofitClient.api
    var nombre by remember { mutableStateOf(initial?.nombre ?: "") }
    var rol by remember { mutableStateOf(initial?.rol ?: "") }
    var acercaDe by remember { mutableStateOf(initial?.acerca_de ?: "") }
    var edadText by remember { mutableStateOf(initial?.edad?.toString() ?: "") }
    var nacionalidad by remember { mutableStateOf(initial?.nacionalidad ?: "") }
    var selectedBanda by remember { mutableStateOf<BandaDTO?>(initial?.banda ?: bandas.firstOrNull()) }
    var expandedBanda by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.medium, shadowElevation = 8.dp) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(min = 300.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (initial == null) "Crear Artista" else "Editar Artista",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = rol, onValueChange = { rol = it }, label = { Text("Rol") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = edadText, onValueChange = { edadText = it.filter { c -> c.isDigit() } }, label = { Text("Edad") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = nacionalidad, onValueChange = { nacionalidad = it }, label = { Text("Nacionalidad") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = acercaDe, onValueChange = { acercaDe = it }, label = { Text("Acerca de") })
                Spacer(Modifier.height(8.dp))

                ExposedDropdownMenuBox(expanded = expandedBanda, onExpandedChange = { expandedBanda = !expandedBanda }) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedBanda?.nombre ?: "Seleccionar banda",
                        onValueChange = {},
                        label = { Text("Banda") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBanda) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expandedBanda, onDismissRequest = { expandedBanda = false }) {
                        bandas.forEach { banda ->
                            DropdownMenuItem(text = { Text(banda.nombre) }, onClick = {
                                selectedBanda = banda
                                expandedBanda = false
                            })
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cancelar", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cancelar")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        if (nombre.isBlank() || rol.isBlank() || selectedBanda == null) return@Button
                        saving = true
                        val body = ArtistaRequest(
                            nombre = nombre,
                            acerca_de = acercaDe.takeIf { it.isNotBlank() },
                            rol = rol,
                            edad = edadText.takeIf { it.isNotBlank() }?.toIntOrNull(),
                            nacionalidad = nacionalidad.takeIf { it.isNotBlank() },
                            banda_id = selectedBanda!!.id
                        )

                        if (initial == null) {
                            api.createArtista(body).enqueue(object : Callback<ArtistaDTO> {
                                override fun onResponse(call: Call<ArtistaDTO>, response: Response<ArtistaDTO>) {
                                    response.body()?.let { onSaved(it) }
                                    saving = false
                                }
                                override fun onFailure(call: Call<ArtistaDTO>, t: Throwable) { saving = false }
                            })
                        } else {
                            api.updateArtista(initial.id, body).enqueue(object : Callback<ArtistaDTO> {
                                override fun onResponse(call: Call<ArtistaDTO>, response: Response<ArtistaDTO>) {
                                    response.body()?.let { onSaved(it) }
                                    saving = false
                                }
                                override fun onFailure(call: Call<ArtistaDTO>, t: Throwable) { saving = false }
                            })
                        }
                    }) {
                        if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else {
                            Icon(Icons.Default.Done, contentDescription = "Guardar", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}