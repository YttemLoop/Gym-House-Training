package com.yttem.gymhousetraining

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoutineUiState(
    val routines: List<RoutineSummary> = emptyList(),
    val isSaving: Boolean = false,
    val isLoadingVersion: Boolean = false,
    val loadedVersion: RoutineVersion? = null,
    val loadedVersionId: String? = null,
    val savedVersion: RoutineVersion? = null,
    val message: String? = null,
    val error: String? = null
)

class RoutineViewModel(
    private val repository: RoutineRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(RoutineUiState())
    val uiState = mutableUiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeRoutines().collect { routines ->
                mutableUiState.update { it.copy(routines = routines) }
            }
        }
    }

    fun saveRoutine(name: String, draft: RoutineVersion) {
        if (mutableUiState.value.isSaving) return
        if (name.isBlank()) {
            mutableUiState.update { it.copy(error = "Escribe un nombre para la rutina.") }
            return
        }
        viewModelScope.launch {
            mutableUiState.update { it.copy(isSaving = true, savedVersion = null, message = null, error = null) }
            try {
                val saved = repository.saveVersion(name, draft)
                mutableUiState.update {
                    it.copy(
                        isSaving = false,
                        savedVersion = saved,
                        message = "${name.trim()} guardada · versión ${saved.version}",
                        error = null
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(
                        isSaving = false,
                        error = "No se pudo guardar. Tus datos del borrador siguen en pantalla."
                    )
                }
            }
        }
    }

    fun loadVersion(versionId: String) {
        if (mutableUiState.value.isLoadingVersion) return
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isLoadingVersion = true, loadedVersion = null, loadedVersionId = versionId, message = null, error = null)
            }
            try {
                val version = repository.loadVersion(versionId)
                mutableUiState.update {
                    it.copy(
                        isLoadingVersion = false,
                        loadedVersion = version,
                        error = if (version == null) "No se pudo encontrar esa versión de la rutina." else null
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(
                        isLoadingVersion = false,
                        loadedVersion = null,
                        error = "No se pudo cargar la rutina. La versión guardada permanece intacta."
                    )
                }
            }
        }
    }

    fun clearLoadedVersion() {
        mutableUiState.update { it.copy(loadedVersion = null, loadedVersionId = null) }
    }

    fun clearMessage() {
        mutableUiState.update { it.copy(message = null, error = null) }
    }
}

class RoutineViewModelFactory(
    private val repository: RoutineRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(RoutineViewModel::class.java))
        return RoutineViewModel(repository) as T
    }
}
