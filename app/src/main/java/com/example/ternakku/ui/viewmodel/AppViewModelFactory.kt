package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.KatalogRepository

class AppViewModelFactory(
    private val auth: AuthRepository,
    private val katalog: KatalogRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(auth) as T
        modelClass.isAssignableFrom(KatalogViewModel::class.java) -> KatalogViewModel(katalog) as T
        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
