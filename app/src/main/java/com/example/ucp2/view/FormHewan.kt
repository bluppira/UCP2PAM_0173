package com.example.ucp2.view

import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.viewmodel.PenyediaViewModel
import com.example.ucp2.viewmodel.FormViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun FormHewan(judul: String, viewModel: FormViewModel, onBack: () -> Unit) {
    val state = viewModel.uiState
    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("< Kembali") }
        Text(
            judul,
            style = MaterialTheme.typography.headlineMedium
        )
        OutlinedTextField(
            value = state.nama, onValueChange = { viewModel.onChange(state.copy(nama = it)) },
            label = { Text("Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.jenis, onValueChange = { viewModel.onChange(state.copy(jenis = it)) },
            label = { Text("Jenis (sapi, kambing, ...)") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.tanggalLahir,
            onValueChange = { viewModel.onChange(state.copy(tanggalLahir = it)) },
            label = { Text("Tanggal lahir (YYYY-MM-DD)") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.harga, onValueChange = { viewModel.onChange(state.copy(harga = it)) },
            label = { Text("Harga") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("tersedia", "terjual").forEach { option ->
                FilterChip(
                    selected = state.status == option,
                    onClick = { viewModel.onChange(state.copy(status = option)) },
                    label = { Text(option) }
                )
            }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = viewModel::save,
            enabled = !state.loading && !state.loadFailed, modifier = Modifier.fillMaxWidth()
        ) { Text(if (state.loading) "Memproses..." else "Simpan") }
    }
}