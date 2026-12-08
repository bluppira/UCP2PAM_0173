package com.example.ucp2.view

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.viewmodel.EntryViewModel
import com.example.ucp2.viewmodel.PenyediaViewModel

@Composable
fun HalamanEntry(
    onBack: () -> Unit,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    FormHewan("Tambah Hewan", viewModel, onBack)
}