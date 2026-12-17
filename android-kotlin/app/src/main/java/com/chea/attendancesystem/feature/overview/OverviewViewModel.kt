package com.chea.attendancesystem.feature.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chea.attendancesystem.core.util.UiState
import com.chea.attendancesystem.feature.classes.ClassRepository
import com.chea.attendancesystem.feature.classes.OverviewClassDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.time.LocalDate

class OverviewViewModel(
    private val repo: ClassRepository
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<OverviewClassDto>>>(UiState.Loading)
    val state = _state.asStateFlow()

    val today: String = LocalDate.now().toString()

    init {
        load()
    }

    fun refresh() {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = try {
                UiState.Success(repo.overview(today))
            } catch (e: Exception) {
                UiState.Error(e.toMessage("Failed to load overview"))
            }
        }
    }

    private fun Exception.toMessage(fallback: String): String {
        if (this is HttpException) {
            val body = response()?.errorBody()?.string()
            val msg = body?.let {
                runCatching { JSONObject(it).optString("error") }.getOrNull()
            }
            if (!msg.isNullOrBlank()) return msg
        }
        return message ?: fallback
    }
}
