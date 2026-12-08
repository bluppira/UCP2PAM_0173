package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2.repositori.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(aplikasiTernak().container.repositoriAuth) }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoriHewan,
                aplikasiTernak().container.repositoriAuth
            )
        }
        initializer { EntryViewModel(aplikasiTernak().container.repositoriHewan) }
        initializer { DetailViewModel(createSavedStateHandle(), aplikasiTernak().container.repositoriHewan) }
        initializer { EditViewModel(createSavedStateHandle(), aplikasiTernak().container.repositoriHewan) }
    }
}