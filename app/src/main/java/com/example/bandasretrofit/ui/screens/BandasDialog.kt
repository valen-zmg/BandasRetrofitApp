package com.example.bandasretrofit.ui.screens

import androidx.compose.foundation.layout.*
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

@Composable
fun BandaFormDialog(
    initial: BandaDTO?,
    onDismiss: () -> Unit,
    onSaved: (BandaDTO) -> Unit
) {
    val api = RetrofitClient.api
    var nombre by remember { mutableStateOf(initial?.nombre ?: "") }
    var genero by remember { mutableStateOf(initial?.genero ?: "") }
    var origen by remember { mutableStateOf(initial?.origen ?: "") }
    var descripcion by remember { mutableStateOf(initial?.descripcion ?: "") }
    var saving by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.medium, shadowElevation = 8.dp) {
            Column(Modifier.padding(16.dp).widthIn(min = 300.dp)) {
                Text(
                    text = if (initial == null) "Crear Banda" else "Editar Banda",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = genero, onValueChange = { genero = it }, label = { Text("Género") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = origen, onValueChange = { origen = it }, label = { Text("Origen") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") })
                Spacer(Modifier.height(12.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cancelar", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cancelar")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        if (nombre.isBlank() || genero.isBlank()) return@Button
                        saving = true
                        val body = BandaRequest(
                            nombre = nombre,
                            descripcion = descripcion.takeIf { it.isNotBlank() },
                            genero = genero,
                            origen = origen.takeIf { it.isNotBlank() }
                        )

                        if (initial == null) {
                            api.createBanda(body).enqueue(object : Callback<BandaDTO> {
                                override fun onResponse(call: Call<BandaDTO>, response: Response<BandaDTO>) {
                                    response.body()?.let { onSaved(it) }
                                    saving = false
                                }
                                override fun onFailure(call: Call<BandaDTO>, t: Throwable) { saving = false }
                            })
                        } else {
                            api.updateBanda(initial.id, body).enqueue(object : Callback<BandaDTO> {
                                override fun onResponse(call: Call<BandaDTO>, response: Response<BandaDTO>) {
                                    response.body()?.let { onSaved(it) }
                                    saving = false
                                }
                                override fun onFailure(call: Call<BandaDTO>, t: Throwable) { saving = false }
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