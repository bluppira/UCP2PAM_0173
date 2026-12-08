package com.example.ucp2.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.ucp2.repositori.RepositoriHewan
import com.example.ucp2.uicontroller.route.DestinasiEdit

class EditViewModel(savedStateHandle: SavedStateHandle, repository: RepositoriHewan) :
    FormViewModel(repository, checkNotNull<Int>(savedStateHandle[DestinasiEdit.itemIdArg]))