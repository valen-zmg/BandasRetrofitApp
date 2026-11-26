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
import com.example.bandasretrofit.data.ArtistaDTO
import com.example.bandasretrofit.data.BandaDTO
import com.example.bandasretrofit.network.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistasScreen() {
    val api = RetrofitClient.api

    var artistas by remember { mutableStateOf(listOf<ArtistaDTO>()) }
    var bandas by remember { mutableStateOf(listOf<BandaDTO>()) }
    var loading by remember { mutableStateOf(true) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ArtistaDTO?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showSuccess(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }
    fun showError(msg: String) { scope.launch { snackbarHostState.showSnackbar(msg) } }

    fun loadArtistas() {
        loading = true
        try {
            api.getArtistas().enqueue(object : Callback<List<ArtistaDTO>> {
                override fun onResponse(call: Call<List<ArtistaDTO>>, response: Response<List<ArtistaDTO>>) {
                    artistas = response.body()?.sortedBy { it.id } ?: emptyList()
                    loading = false
                    if (response.isSuccessful) showSuccess("Artistas cargados")
                    else showError("Error del servidor: ${response.code()}")
                }
                override fun onFailure(call: Call<List<ArtistaDTO>>, t: Throwable) {
                    loading = false
                    showError("Error al cargar artistas")
                }
            })
        } catch (e: Exception) {
            loading = false
            showError("Excepción: ${e.message}")
        }
    }

    fun loadBandas() {
        try {
            api.getBandas().enqueue(object : Callback<List<BandaDTO>> {
                override fun onResponse(call: Call<List<BandaDTO>>, response: Response<List<BandaDTO>>) {
                    bandas = response.body() ?: emptyList()
                }
                override fun onFailure(call: Call<List<BandaDTO>>, t: Throwable) { /* noop */ }
            })
        } catch (_: Exception) {}
    }

    LaunchedEffect(Unit) {
        loadBandas()
        loadArtistas()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Artistas") },
                actions = {
                    IconButton(onClick = { loadBandas(); loadArtistas() }) {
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
                LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
                    items(artistas) { artista ->
                        ArtistaCard(
                            artista = artista,
                            onEdit = { editing = artista; showForm = true },
                            onDelete = {
                                try {
                                    api.deleteArtista(artista.id).enqueue(object : Callback<Map<String, String>> {
                                        override fun onResponse(call: Call<Map<String, String>>, response: Response<Map<String, String>>) {
                                            if (response.isSuccessful) {
                                                artistas = artistas.filter { it.id != artista.id }
                                                showSuccess("Eliminado correctamente")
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
                ArtistaFormDialog(
                    bandas = bandas,
                    initial = editing,
                    onDismiss = { showForm = false },
                    onSaved = { saved ->
                        val exists = artistas.any { it.id == saved.id }
                        artistas = if (exists) artistas.map { if (it.id == saved.id) saved else it } else (artistas + saved).sortedBy { it.id }
                        showForm = false
                        showSuccess(if (exists) "Actualizado correctamente" else "Creado correctamente")
                    }
                )
            }
        }
    }
}