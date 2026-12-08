package com.example.ucp2.view

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.viewmodel.EditViewModel
import com.example.ucp2.viewmodel.PenyediaViewModel

@Composable
fun HalamanEdit(
    onBack: () -> Unit,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    FormHewan("Edit Hewan", viewModel, onBack)
}