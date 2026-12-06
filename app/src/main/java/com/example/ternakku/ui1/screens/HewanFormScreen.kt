package com.example.ternakku.ui1.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.HewanRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: String?,
    hewanViewModel: HewanViewModel,
    onBackClick: () -> Unit
) {
    val uiState by hewanViewModel.uiState.collectAsState()
    val isEdit = !hewanId.isNullOrBlank()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var jumlahText by remember { mutableStateOf("") }
    var hargaText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Tersedia") }
    var deskripsi by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(hewanId) {
        if (isEdit && hewanId != null) {
            hewanViewModel.loadHewanById(hewanId)
        }
    }

    LaunchedEffect(uiState.selectedHewan, isEdit) {
        val existing = uiState.selectedHewan
        if (isEdit && existing != null && existing.id == hewanId) {
            nama = existing.nama
            jenis = existing.jenis
            jumlahText = existing.jumlah.toString()
            hargaText = existing.harga.toLong().toString()
            status = existing.status.ifBlank { "Tersedia" }
            deskripsi = existing.deskripsi.orEmpty()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it; localError = null },
                label = { Text("Nama Hewan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it; localError = null },
                label = { Text("Jenis (misal: Sapi, Kambing)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jumlahText,
                onValueChange = { jumlahText = it; localError = null },
                label = { Text("Jumlah") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = hargaText,
                onValueChange = { hargaText = it; localError = null },
                label = { Text("Harga") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = { Text("Status") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi (Opsional)") },
                modifier = Modifier.fillMaxWidth()
            )

            val errorText = localError ?: uiState.errorMessage
            if (errorText != null) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    val jumlah = jumlahText.toIntOrNull()
                    val harga = hargaText.toDoubleOrNull()
                    if (nama.isBlank() || jenis.isBlank() || jumlah == null || harga == null) {
                        localError = "Nama, jenis, jumlah, dan harga wajib diisi dengan benar"
                        return@Button
                    }

                    val payload = HewanRequest(
                        nama = nama.trim(),
                        jenis = jenis.trim(),
                        jumlah = jumlah,
                        harga = harga,
                        status = status.trim().ifBlank { "Tersedia" },
                        deskripsi = deskripsi.trim().ifBlank { null }
                    )

                    if (isEdit && hewanId != null) {
                        hewanViewModel.updateHewan(hewanId, payload, onSuccess = onBackClick)
                    } else {
                        hewanViewModel.createHewan(payload, onSuccess = onBackClick)
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan Data")
            }
        }
    }
}