package com.example.sleeptrack.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrack.data.SleepEntry
import com.example.sleeptrack.data.SleepRepository
import com.example.sleeptrack.data.WeeklySummary
import com.example.sleeptrack.widget.SleepWidget
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SleepViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = SleepRepository.from(app)

    // Valori correnti dei controlli di inserimento
    var hours by mutableFloatStateOf(7.5f)
        private set
    var quality by mutableIntStateOf(3)
        private set

    // Elenco delle ultime notti (si aggiorna da solo)
    val entries: StateFlow<List<SleepEntry>> = repository.observeLatest(30)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Medie degli ultimi 7 giorni
    val summary: StateFlow<WeeklySummary> = repository.observeWeeklySummary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WeeklySummary())

    // Cambia le ore di +/- 0,5 restando tra 0 e 16
    fun changeHours(delta: Float) {
        hours = (hours + delta).coerceIn(0f, 16f)
    }

    fun setQuality(value: Int) {
        quality = value.coerceIn(1, 5)
    }

    // Salva la notte e aggiorna il widget
    fun save() {
        viewModelScope.launch {
            repository.save(hours, quality)
            SleepWidget().updateAll(getApplication())
        }
    }
}
