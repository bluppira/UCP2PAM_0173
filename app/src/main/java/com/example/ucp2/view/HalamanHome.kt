package com.example.ucp2.view

import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.viewmodel.PenyediaViewModel
import com.example.ucp2.viewmodel.HomeViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    onAdd: () -> Unit,
    onDetail: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    // Dijalankan lagi setiap kembali ke layar ini, jadi data selalu sinkron
    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Hewan") },
                actions = {
                    TextButton(onClick = { viewModel.load() }) { Text("Muat ulang") }
                    TextButton(onClick = viewModel::logout) { Text("Logout") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd) { Text("+ Tambah") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = state.query, onValueChange = viewModel::search,
                label = { Text("Cari nama atau jenis") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }
            if (!state.loading && state.error == null && state.filtered.isEmpty()) {
                Text("Belum ada data", modifier = Modifier.padding(top = 16.dp))
            }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)
            ) {
                items(state.filtered, key = { it.id }) { hewan ->
                    Card(onClick = { onDetail(hewan.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(hewan.nama, style = MaterialTheme.typography.titleMedium)
                            Text("${hewan.jenis} • ${hewan.status}")
                            Text("Rp ${hewan.harga}")
                        }
                    }
                }
            }
        }
    }
}