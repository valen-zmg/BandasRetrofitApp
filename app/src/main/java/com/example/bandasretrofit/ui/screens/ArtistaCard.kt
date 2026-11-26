package com.example.bandasretrofit.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bandasretrofit.data.ArtistaDTO
import com.example.bandasretrofit.ui.theme.orangeColor
import com.example.bandasretrofit.ui.theme.redColor

@Composable
fun ArtistaCard(
    artista: ArtistaDTO,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(artista.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Rol: ${artista.rol}")
                Text("Banda: ${artista.banda?.nombre ?: "Sin banda"}")
                artista.edad?.let { Text("Edad: $it") }
                artista.nacionalidad?.let { Text("Nacionalidad: $it") }
                artista.acerca_de?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = orangeColor)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = redColor)
            }
        }
    }
}