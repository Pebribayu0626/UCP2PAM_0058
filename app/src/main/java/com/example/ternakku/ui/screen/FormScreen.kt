package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.data.model.KatalogRequest
import com.example.ternakku.ui.viewmodel.KatalogViewModel

/** Form dipakai untuk Tambah (id == null) dan Edit (id != null). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(vm: KatalogViewModel, id: Int?, onBack: () -> Unit) {
    val detail by vm.detail.collectAsStateWithLifecycle()
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var umur by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(id) { if (id != null) vm.loadDetail(id) }
    LaunchedEffect(detail) {
        if (id != null) detail?.let {
            nama = it.nama
            jenis = it.jenis
            umur = it.umur.toString()
            harga = it.harga.toLong().toString()
            deskripsi = it.deskripsi.orEmpty()
        }
    }
    LaunchedEffect(Unit) { vm.done.collect { onBack() } }
    LaunchedEffect(Unit) { vm.events.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tambah Ternak" else "Edit Ternak") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(nama, { nama = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(jenis, { jenis = it }, label = { Text("Jenis") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                umur, { umur = it }, label = { Text("Umur (bulan)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                harga, { harga = it }, label = { Text("Harga") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(deskripsi, { deskripsi = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    val u = umur.toIntOrNull()
                    val h = harga.toDoubleOrNull()
                    if (nama.isBlank() || jenis.isBlank() || u == null || h == null) {
                        error = "Nama, jenis, umur, dan harga wajib diisi dengan benar"
                    } else {
                        error = null
                        vm.save(id, KatalogRequest(nama.trim(), jenis.trim(), u, h, deskripsi.ifBlank { null }))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simpan") }
        }
    }
}
