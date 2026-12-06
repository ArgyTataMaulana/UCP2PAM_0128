package com.argy.ucp2pam_0128.view

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiEdit
import com.argy.ucp2pam_0128.viewmodel.EditViewModel
import com.argy.ucp2pam_0128.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(viewModel.isSessionExpired) {
        if (viewModel.isSessionExpired) {
            onSessionExpired()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (viewModel.isLoading && viewModel.uiStateHewan.detailHewan.id == 0) {
            LoadingScreen(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            )
        } else {
            EntryHewanBody(
                uiStateHewan = viewModel.uiStateHewan,
                isLoading = viewModel.isLoading,
                errorMessage = viewModel.errorMessage,
                onHewanValueChange = viewModel::updateUiState,
                onSaveClick = {
                    coroutineScope.launch {
                        if (viewModel.editSatuHewan()) {
                            navigateBack()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            )
        }
    }
}
