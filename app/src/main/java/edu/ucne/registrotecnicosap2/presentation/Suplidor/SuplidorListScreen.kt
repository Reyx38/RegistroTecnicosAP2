package edu.ucne.registrotecnicosap2.presentation.suplidores

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucne.registrotecnicosap2.Data.Remote.Dto.SuplidorDto
import edu.ucne.registrotecnicosap2.presentation.Suplidor.SuplidorEvent
import edu.ucne.registrotecnicosap2.presentation.Suplidor.SuplidorViewModel
import edu.ucne.registrotecnicosap2.presentation.Suplidor.SuplidoresUiState
import java.text.NumberFormat
import java.util.*


@Composable
fun SuplidorListScreen(
    viewModel: SuplidorViewModel = hiltViewModel(),
    createSuplidor: () -> Unit,
    onEditSuplidor: (Int?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SuplidorListBodyScreen(
        uiState,
        createSuplidor,
        onEditSuplidor,
        onDeleteSuplidor = { id ->
            viewModel.OnEvent(SuplidorEvent.SuplidorIdChange(id))
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuplidorListBodyScreen(
    uiState: SuplidoresUiState,
    createSuplidor: () -> Unit,
    onEditSuplidor: (Int?) -> Unit,
    onDeleteSuplidor: (Int) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    var suplidorDelete by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Lista de Suplidores",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = createSuplidor) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar Nuevo Suplidor")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(12.dp)
        ) {
            // Mostrar LoadingBar mientras se cargan los datos
            if (uiState.isLoading) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Cargando suplidores...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Mostrar lista de suplidores cuando no está cargando
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    if (uiState.suplidores.isEmpty()) {
                        // Mostrar mensaje cuando no hay suplidores
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No hay suplidores registrados",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Presiona el botón + para agregar un nuevo suplidor",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            items(uiState.suplidores) { suplidor ->
                                SuplidorRow(
                                    suplidor,
                                    onEditSuplidor,
                                    onDelete = {
                                        suplidorDelete = it
                                        showDialog = true
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }

        // Diálogo de confirmación para eliminar
        if (showDialog) {
            val suplidor = uiState.suplidores.firstOrNull { it.suplidorId == suplidorDelete }
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Confirmar eliminación") },
                text = { Text("¿Estás seguro de que deseas eliminar el suplidor ${suplidor?.Nombre}?") },
                confirmButton = {
                    TextButton(onClick = {
                        suplidor?.let { onDeleteSuplidor(it.suplidorId!!) }
                        showDialog = false
                    }) {
                        Text("Sí")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun SuplidorRow(
    suplidor: SuplidorDto?,
    onEdit: (Int?) -> Unit,
    onDelete: (Int) -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "DO"))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(2f)) {
                Text(
                    text = "ID: ${suplidor?.suplidorId}",
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = suplidor?.Nombre ?: "",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = formatoMoneda.format(suplidor?.precio),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onEdit(suplidor?.suplidorId) }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar Suplidor",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { onDelete(suplidor?.suplidorId!!) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar Suplidor",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PreviewSuplidorList() {
    val suplidores = listOf(
        SuplidorDto(
            suplidorId = 1,
            Nombre = "Ferretería El Martillo",
            precio = 15000.0
        ),
        SuplidorDto(
            suplidorId = 2,
            Nombre = "Distribuidora Central",
            precio = 25000.0
        ),
        SuplidorDto(
            suplidorId = 3,
            Nombre = "Suministros Técnicos",
            precio = 18500.0
        )
    )

    val mockUiState = SuplidoresUiState(
        suplidores = suplidores,
        isLoading = false
    )

    SuplidorListBodyScreen(
        uiState = mockUiState,
        createSuplidor = { /* Mock function */ },
        onEditSuplidor = { /* Mock function */ },
        onDeleteSuplidor = { /* Mock function */ }
    )
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PreviewSuplidorListLoading() {
    val mockUiState = SuplidoresUiState(
        suplidores = emptyList(),
        isLoading = true
    )

    SuplidorListBodyScreen(
        uiState = mockUiState,
        createSuplidor = { /* Mock function */ },
        onEditSuplidor = { /* Mock function */ },
        onDeleteSuplidor = { /* Mock function */ }
    )
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PreviewSuplidorListEmpty() {
    val mockUiState = SuplidoresUiState(
        suplidores = emptyList(),
        isLoading = false
    )

    SuplidorListBodyScreen(
        uiState = mockUiState,
        createSuplidor = { /* Mock function */ },
        onEditSuplidor = { /* Mock function */ },
        onDeleteSuplidor = { /* Mock function */ }
    )
}