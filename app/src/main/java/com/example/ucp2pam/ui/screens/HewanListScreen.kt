package com.example.ucp2pam.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ucp2pam.data.remote.Hewan
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import com.example.ucp2pam.ui.viewmodel.UiState
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    vm: HewanViewModel,
    username: String,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val state by vm.filtered.collectAsState()
    val query by vm.query.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var deleteTarget by remember { mutableStateOf<Hewan?>(null) }

    LaunchedEffect(Unit) { vm.loadAll() }
    LaunchedEffect(Unit) { vm.message.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Hewan") },
                actions = {
                    Text(username, style = MaterialTheme.typography.labelMedium)
                    TextButton(onClick = onLogout) { Text("Keluar") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = vm::onQueryChange,
                placeholder = { Text("Cari nama / jenis / status") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { vm.onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when (val s = state) {
                is UiState.Loading, UiState.Idle ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                is UiState.Error ->
                    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = vm::loadAll) { Text("Coba lagi") }
                    }
                is UiState.Success ->
                    if (s.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Belum ada data hewan") }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(s.data, key = { it.id }) { h ->
                                HewanItem(h, onClick = { onEdit(h.id) }, onDelete = { deleteTarget = h })
                            }
                        }
                    }
            }
        }
    }

    deleteTarget?.let { h ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus data?") },
            text = { Text("Hewan \"${h.nama}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(h.id); deleteTarget = null }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun HewanItem(h: Hewan, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(h.nama, style = MaterialTheme.typography.titleMedium)
                Text("${h.jenis} • ${h.status}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(h.harga),
                    style = MaterialTheme.typography.bodyLarge
                )
                h.tanggalLahir?.let { Text("Lahir: $it", style = MaterialTheme.typography.bodySmall) }
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Hapus") }
        }
    }
}