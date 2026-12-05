package com.example.lampcontroler.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.lampcontroler.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LampUiState(
    val isLoading: Boolean = false,
    val lamp: LampState? = null,
    val error: String? = null
) {
    val isOn get() = lamp?.isOn ?: false
    val brightness get() = lamp?.brightness ?: 0
    val color get() = lamp?.color ?: ""
}

@HiltViewModel
class LampViewModel @Inject constructor(
    private val getLampState: GetLampStateUseCase,
    private val setPower: SetPowerUseCase,
    private val setBrightness: SetBrightnessUseCase,
    private val setColor: SetColorUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LampUiState())
    val uiState = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() = launchRequest { getLampState() }

    fun onPowerChanged(isOn: Boolean) {
        _uiState.update { it.copy(lamp = it.lamp?.copy(isOn = isOn) ?: LampState(isOn, 0, "")) }
        launchRequest { setPower(isOn) }
    }

    fun onBrightnessChanged(value: Int) {
        _uiState.update { it.copy(lamp = it.lamp?.copy(brightness = value) ?: LampState(false, value, "")) }
        launchRequest { setBrightness(value) }
    }

    fun onColorChanged(color: String) {
        _uiState.update { it.copy(lamp = it.lamp?.copy(color = color) ?: LampState(false, 0, color)) }
        launchRequest { setColor(color) }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }

    private fun launchRequest(block: suspend () -> LampState) {
        viewModelScope.launch {
            runCatching { block() }
                .onSuccess { state ->
                    _uiState.update { it.copy(isLoading = false, lamp = state) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Ошибка сети") }
                }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LampScreen(viewModel: LampViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var sliderPos by remember(state.brightness) { mutableFloatStateOf(state.brightness.toFloat()) }
    var expanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text("Лампа") }) }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Состояние: ${if (state.isOn) "ВКЛ" else "ВЫКЛ"}")

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Питание", Modifier.weight(1f))
                Switch(
                    checked = state.isOn,
                    onCheckedChange = viewModel::onPowerChanged
                )
            }

            Text("Яркость: ${sliderPos.toInt()}%")
            Slider(
                value = sliderPos,
                onValueChange = { sliderPos = it },
                onValueChangeFinished = { viewModel.onBrightnessChanged(sliderPos.toInt()) },
                valueRange = 0f..100f
            )

            Box {
                Button(onClick = { expanded = true }) {
                    Text("Цвет: ${state.color.ifEmpty { "не выбран" }}")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    listOf("red", "green", "blue", "yellow", "white").forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                expanded = false
                                viewModel.onColorChanged(c)
                            }
                        )
                    }
                }
            }
        }
    }
}