package com.argy.ucp2pam_0128.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.argy.ucp2pam_0128.R
import com.argy.ucp2pam_0128.modeldata.DataHewan
import com.argy.ucp2pam_0128.modeldata.formatRupiah
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiDetail
import com.argy.ucp2pam_0128.viewmodel.DetailViewModel
import com.argy.ucp2pam_0128.viewmodel.PenyediaViewModel
import com.argy.ucp2pam_0128.viewmodel.StatusUIDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.getSatuHewan()
    }

    LaunchedEffect(viewModel.isSessionExpired) {
        if (viewModel.isSessionExpired) {
            onSessionExpired()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            val uiState = viewModel.statusUIDetail
            if (uiState is StatusUIDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(uiState.satuHewan.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_small))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.update)
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        BodyDetailDataHewan(
            statusUIDetail = viewModel.statusUIDetail,
            errorMessage = viewModel.errorMessage,
            retryAction = viewModel::getSatuHewan,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusSatuHewan()) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

@Composable
private fun BodyDetailDataHewan(
    statusUIDetail: StatusUIDetail,
    errorMessage: String?,
    retryAction: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    when (statusUIDetail) {
        is StatusUIDetail.Loading -> LoadingScreen(modifier = modifier)
        is StatusUIDetail.Error -> ErrorScreen(
            pesan = statusUIDetail.pesan,
            retryAction = retryAction,
            modifier = modifier
        )
        is StatusUIDetail.Success -> {
            Column(
                modifier = modifier
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                DetailDataHewan(
                    hewan = statusUIDetail.satuHewan,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let { pesan ->
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                OutlinedButton(
                    onClick = { deleteConfirmationRequired = true },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.delete))
                }
            }
        }
    }

    if (deleteConfirmationRequired) {
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                deleteConfirmationRequired = false
                onDelete()
            },
            onDeleteCancel = { deleteConfirmationRequired = false },
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
        )
    }
}

@Composable
fun DetailDataHewan(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            BarisDetailData(
                labelResID = R.string.nama_label,
                itemDetail = hewan.nama
            )
            BarisDetailData(
                labelResID = R.string.jenis_label,
                itemDetail = hewan.jenis
            )
            BarisDetailData(
                labelResID = R.string.harga_label,
                itemDetail = formatRupiah(hewan.harga)
            )
            BarisDetailData(
                labelResID = R.string.tanggal_lahir_label,
                itemDetail = hewan.tanggalLahir?.ifBlank { "-" } ?: "-"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.status_label))
                Spacer(modifier = Modifier.weight(1f))
                StatusBadge(status = hewan.status)
            }
        }
    }
}

@Composable
private fun BarisDetailData(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(text = itemDetail, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDeleteCancel,
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(stringResource(R.string.tanya_hapus)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(stringResource(R.string.yes))
            }
        }
    )
}
