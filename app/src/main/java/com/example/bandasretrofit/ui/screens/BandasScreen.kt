package com.example.bandasretrofit.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bandasretrofit.data.BandaDTO
import com.example.bandasretrofit.network.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BandasScreen() {
    val api = RetrofitClient.api

    var bandas by remember { mutableStateOf(listOf<BandaDTO>()) }
    var loading by remember { mutableStateOf(true) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<BandaDTO?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showSuccess(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }
    fun showError(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }

    fun loadBandas() {
        loading = true
        try {
            api.getBandas().enqueue(object : Callback<List<BandaDTO>> {
                override fun onResponse(call: Call<List<BandaDTO>>, response: Response<List<BandaDTO>>) {
                    bandas = response.body()?.sortedBy { it.id } ?: emptyList()
                    loading = false
                    if (response.isSuccessful) showSuccess("Bandas cargadas")
                    else showError("Error del servidor: ${response.code()}")
                }
                override fun onFailure(call: Call<List<BandaDTO>>, t: Throwable) {
                    loading = false
                    showError("Error al cargar bandas")
                }
            })
        } catch (e: Exception) {
            loading = false
            showError("Excepción: ${e.message}")
        }
    }

    LaunchedEffect(Unit) { loadBandas() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Bandas") },
                actions = {
                    IconButton(onClick = { loadBandas() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showForm = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                    items(bandas) { banda ->
                        BandaCard(
                            banda = banda,
                            onEdit = { editing = banda; showForm = true },
                            onDelete = {
                                try {
                                    api.deleteBanda(banda.id).enqueue(object : Callback<Map<String, String>> {
                                        override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                                            if (response.isSuccessful) {
                                                bandas = bandas.filter { it.id != banda.id }
                                                showSuccess("Eliminada correctamente")
                                            } else {
                                                showError("No se pudo eliminar: ${response.code()}")
                                            }
                                        }
                                        override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                                            showError("Error al eliminar")
                                        }
                                    })
                                } catch (e: Exception) {
                                    showError("Excepción: ${e.message}")
                                }
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            if (showForm) {
                BandaFormDialog(
                    initial = editing,
                    onDismiss = { showForm = false },
                    onSaved = { saved ->
                        val exists = bandas.any { it.id == saved.id }
                        bandas = if (exists) bandas.map { if (it.id == saved.id) saved else it } else (bandas + saved).sortedBy { it.id }
                        showForm = false
                        showSuccess(if (exists) "Actualizada correctamente" else "Creada correctamente")
                    }
                )
            }
        }
    }
}