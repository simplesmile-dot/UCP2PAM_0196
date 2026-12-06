package com.example.ternakku.ui1.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    hewanId: String,
    hewanViewModel: HewanViewModel,
    onBackClick: () -> Unit
) {
    val uiState by hewanViewModel.uiState.collectAsState()
    val detail = uiState.selectedHewan

    LaunchedEffect(hewanId) {
        hewanViewModel.loadHewanById(hewanId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (detail != null) {
                Card(modifier = Modifier.padding(4.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = detail.nama, style = MaterialTheme.typography.headlineSmall)
                        Text(text = "Jenis: ${detail.jenis}")
                        Text(text = "Jumlah: ${detail.jumlah}")
                        Text(text = "Harga: Rp ${detail.harga.toLong()}")
                        Text(text = "Status: ${detail.status}")
                        Text(text = "Deskripsi: ${detail.deskripsi ?: "-"}")
                    }
                }
            } else if (uiState.errorMessage != null) {
                Text(text = uiState.errorMessage ?: "", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}