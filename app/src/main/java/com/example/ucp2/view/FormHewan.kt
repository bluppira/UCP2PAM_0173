package com.example.ucp2.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2.viewmodel.FormViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
        Text(judul, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = state.nama, onValueChange = { viewModel.onChange(state.copy(nama = it)) },
            label = { Text("Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.jenis, onValueChange = { viewModel.onChange(state.copy(jenis = it)) },
            label = { Text("Jenis (sapi, kambing, ...)") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        PilihTanggal(state.tanggalLahir) { viewModel.onChange(state.copy(tanggalLahir = it)) }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihTanggal(value: String, onChange: (String) -> Unit) {
    var buka by remember { mutableStateOf(false) }

    OutlinedButton(onClick = { buka = true }, modifier = Modifier.fillMaxWidth()) {
        Text(if (value.isBlank()) "Pilih tanggal lahir" else "Tanggal lahir: $value")
    }

    if (buka) {
        // DatePicker memakai waktu UTC
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
        val hariIni = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (value.isBlank()) null else format.parse(value)?.time,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    format.format(Date(utcTimeMillis)) == hariIni

                override fun isSelectableYear(year: Int) = year <= hariIni.take(4).toInt()
            }
        )
        DatePickerDialog(
            onDismissRequest = { buka = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onChange(format.format(Date(it))) }
                    buka = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { buka = false }) { Text("Batal") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}