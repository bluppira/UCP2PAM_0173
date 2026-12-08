package com.example.ucp2.view

import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.viewmodel.PenyediaViewModel
import com.example.ucp2.viewmodel.DetailViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HalamanDetail(
    onEdit: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.deleted) { if (state.deleted) onBack() }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text("< Kembali") }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.hewan?.let { hewan ->
            Text(hewan.nama, style = MaterialTheme.typography.headlineMedium)
            Text("Jenis: ${hewan.jenis}")
            Text("Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}")
            Text("Harga: Rp ${hewan.harga}")
            Text("Status: ${hewan.status}")
            Button(onClick = { onEdit(hewan.id) }, modifier = Modifier.fillMaxWidth()) { Text("Edit") }
            OutlinedButton(
                onClick = { confirmDelete = true },
                enabled = !state.loading, modifier = Modifier.fillMaxWidth()
            ) { Text("Hapus") }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Hapus data?") },
            text = { Text("Data yang dihapus tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete() }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Batal") } }
        )
    }
}