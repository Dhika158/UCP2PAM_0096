package com.example.ucp2pam.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.ui.viewmodel.HewanViewModel
import com.example.ternakku.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(vm: HewanViewModel, id: Int?, onBack: () -> Unit) {
    val detail by vm.detail.collectAsState()
    val saving by vm.saving.collectAsState()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var error by remember { mutableStateOf<String?>(null) }

    // Mode edit: ambil detail dari API, lalu isi form
    LaunchedEffect(id) {
        if (id != null) vm.loadDetail(id) else vm.clearDetail()
    }
    LaunchedEffect(detail) {
        (detail as? UiState.Success<Hewan>)?.data?.let {
            nama = it.nama; jenis = it.jenis; harga = it.harga.toString()
            tanggal = it.tanggalLahir.orEmpty(); status = it.status
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tambah Hewan" else "Edit Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                }
            )
        }
    ) { padding ->
        if (id != null && detail is UiState.Loading) {
            Box(Modifier.padding(padding).fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (detail is UiState.Error) {
                Text((detail as UiState.Error).message, color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(nama, { nama = it }, label = { Text("Nama") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(jenis, { jenis = it }, label = { Text("Jenis (mis. Sapi, Kambing)") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(harga, { harga = it.filter(Char::isDigit) }, label = { Text("Harga (Rp)") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(tanggal, { tanggal = it }, label = { Text("Tanggal lahir (YYYY-MM-DD)") },
                singleLine = true, modifier = Modifier.fillMaxWidth())

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("tersedia", "terjual").forEach { opt ->
                    FilterChip(selected = status == opt, onClick = { status = opt }, label = { Text(opt) })
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                enabled = !saving,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val hargaInt = harga.toIntOrNull()
                    error = when {
                        nama.isBlank() -> "Nama wajib diisi"
                        jenis.isBlank() -> "Jenis wajib diisi"
                        hargaInt == null || hargaInt <= 0 -> "Harga harus berupa angka > 0"
                        tanggal.isNotBlank() && !Regex("""\d{4}-\d{2}-\d{2}""").matches(tanggal) ->
                            "Format tanggal harus YYYY-MM-DD"
                        else -> null
                    }
                    if (error == null) {
                        vm.save(
                            id,
                            HewanRequest(nama.trim(), jenis.trim(), hargaInt!!, tanggal.ifBlank { null }, status),
                            onSuccess = onBack
                        )
                    }
                }
            ) {
                if (saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (id == null) "Simpan" else "Perbarui")
            }
        }
    }
}