package com.example.ternakku.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.ui.viewmodel.KatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    vm: KatalogViewModel,
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit,
    onLogout: () -> Unit,
    onUnauthorized: () -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    // Muat ulang tiap layar ini tampil (sinkron setelah tambah/edit/hapus)
    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onUnauthorized() }
    LaunchedEffect(Unit) { vm.events.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Ternak") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { vm.onQuery(it); vm.load() },
                label = { Text("Cari hewan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            when {
                state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null -> Column(
                    Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { vm.load() }) { Text("Coba lagi") }
                }
                state.items.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("Belum ada data")
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { k ->
                        Card(Modifier.fillMaxWidth().clickable { onOpen(k.id) }) {
                            Column(Modifier.padding(16.dp)) {
                                Text(k.nama, style = MaterialTheme.typography.titleMedium)
                                Text("${k.jenis} • ${k.umur} bln • Rp ${k.harga.toLong()}")
                            }
                        }
                    }
                }
            }
        }
    }
}
