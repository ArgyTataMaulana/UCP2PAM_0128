package com.argy.ucp2pam_0128.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.argy.ucp2pam_0128.repositori.AplikasiTernakKU

fun CreationExtras.aplikasiTernakKU(): AplikasiTernakKU =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernakKU

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                aplikasiTernakKU().container.repositoryAuth,
                aplikasiTernakKU().container.tokenManager
            )
        }
        initializer {
            RegisterViewModel(
                aplikasiTernakKU().container.repositoryAuth
            )
        }
        initializer {
            HomeViewModel(
                aplikasiTernakKU().container.repositoryDataHewan,
                aplikasiTernakKU().container.tokenManager
            )
        }
        initializer {
            EntryViewModel(
                aplikasiTernakKU().container.repositoryDataHewan,
                aplikasiTernakKU().container.tokenManager
            )
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakKU().container.repositoryDataHewan,
                aplikasiTernakKU().container.tokenManager
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakKU().container.repositoryDataHewan,
                aplikasiTernakKU().container.tokenManager
            )
        }
    }
}
