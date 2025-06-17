package edu.ucne.registrotecnicosap2.presentation.Suplidor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucne.registrotecnicosap2.Data.Remote.Dto.SuplidorDto
import edu.ucne.registrotecnicosap2.Data.Remote.Resource
import edu.ucne.registrotecnicosap2.Data.repository.SuplidorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SuplidorViewModel @Inject constructor(
    private val suplidoresRepository: SuplidorRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SuplidoresUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getSuplidores()
    }

    fun OnEvent(event: SuplidorEvent) {
        when (event) {
            SuplidorEvent.GetSuplidor -> getSuplidores()
            is SuplidorEvent.NombreChange -> NombreChange(event.nombre)
            SuplidorEvent.Nuevo -> Nuevo()
            SuplidorEvent.PostSuplidor -> addSuplidor()
            is SuplidorEvent.PrecioChange ->PrecioChange (event.precio)
            is SuplidorEvent.SuplidorIdChange -> SuplidorIdChange(event.suplidorId)
        }
    }
    fun getSuplidor(SuplidorId : Int?){
        viewModelScope.launch {
            if (SuplidorId!! > 0) {
                suplidoresRepository.getVehiculo(SuplidorId).collect { resource ->
                    when (resource) {
                        is Resource.Success -> {
                            val suplidor = resource.data
                            _uiState.update {
                                it.copy(
                                    suplidoresId = suplidor?.suplidorId,
                                    nombre = suplidor?.Nombre ?: "",
                                    precio = suplidor?.precio ?: 0.0,
                                    isLoading = false,
                                    errorMessage = null
                                )
                            }
                        }
                        is Resource.Error -> {
                            _uiState.update {
                                it.copy(
                                    errorMessage = resource.message ?: "Error al cargar el vehículo",
                                    isLoading = false
                                )
                            }
                        }
                        is Resource.Loading -> {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
            }
        }
    }


    fun addSuplidor() {
        viewModelScope.launch {
            if (_uiState.value.nombre.isNullOrBlank()) {
                _uiState.update {
                    it.copy(errorDescripcion = "el campo nombre no puede estar vacio")
                }
                return@launch
            }
            if (_uiState.value.precio <= 0) {
                _uiState.update {
                    it.copy(errorPrecio = "Este campo es obligatorio y debe ser mayor que cero ")
                }
                return@launch
            }

            suplidoresRepository.saveSuplidor(_uiState.value.toEntity())
        }
    }

    private fun PrecioChange(precio: Double) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(precio = precio)
            }
        }
    }

    private fun NombreChange(nombre: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(nombre = nombre)
            }
        }
    }

    private fun SuplidorIdChange(suplidorId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(suplidoresId = suplidorId)
            }
        }
    }

    private fun Nuevo() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    nombre = "",
                    precio = 0.0,
                    errorDescripcion = "",
                    errorPrecio = "",
                    errorMessage = "",
                )
            }
        }
    }

    fun validarCampos(): Boolean {
        return !_uiState.value.nombre.isNullOrBlank()
    }

    fun update() {
        viewModelScope.launch {
            suplidoresRepository.editSuplidor(
                SuplidorDto(
                    suplidorId = _uiState.value.suplidoresId ?: 0,
                    Nombre = _uiState.value.nombre ?: "",
                    precio = _uiState.value.precio
                )
            )
        }
    }

    private fun getSuplidores() {
        viewModelScope.launch {
            suplidoresRepository.getSuplidores().collectLatest { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update {
                            it.copy(isLoading = true)
                        }
                    }

                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                suplidores = result.data ?: emptyList(),
                                isLoading = false
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                errorMessage = result.message ?: "Error desconocido",
                                isLoading = false
                            )
                        }
                    }
                }
            }
        }
    }


    fun SuplidoresUiState.toEntity() = SuplidorDto(
        suplidorId = suplidoresId ?: 0,
        Nombre = nombre ?: "",
        precio = precio
    )

}