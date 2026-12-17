package com.example.sleeptrack.data

import android.content.Context
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Medie degli ultimi 7 giorni (oggi incluso). */
data class WeeklySummary(
    val count: Int = 0,
    val avgHours: Double = 0.0,
    val avgQuality: Double = 0.0
)

/** Unico punto di accesso ai dati per ViewModel e widget. */
class SleepRepository private constructor(private val dao: SleepDao) {

    // Primo giorno della finestra di 7 giorni: oggi e i 6 precedenti
    private fun weekStart(): Long = LocalDate.now().toEpochDay() - 6

    // Calcola le medie da una lista di notti
    private fun buildSummary(list: List<SleepEntry>): WeeklySummary =
        if (list.isEmpty()) WeeklySummary()
        else WeeklySummary(
            count = list.size,
            avgHours = list.map { it.hours.toDouble() }.average(),
            avgQuality = list.map { it.quality.toDouble() }.average()
        )

    // --- Per la UI (aggiornamento automatico) ---
    fun observeLatest(limit: Int = 30): Flow<List<SleepEntry>> = dao.observeLatest(limit)

    fun observeWeeklySummary(): Flow<WeeklySummary> =
        dao.observeSince(weekStart()).map { buildSummary(it) }

    // --- Per il widget (lettura singola) ---
    suspend fun getLastEntry(): SleepEntry? = dao.getLatest()

    suspend fun getWeeklySummary(): WeeklySummary = buildSummary(dao.getSince(weekStart()))

    // Salva la notte di oggi
    suspend fun save(hours: Float, quality: Int) {
        dao.upsert(
            SleepEntry(
                dateEpochDay = LocalDate.now().toEpochDay(),
                hours = hours,
                quality = quality
            )
        )
    }

    companion object {
        fun from(context: Context): SleepRepository =
            SleepRepository(SleepDatabase.getInstance(context).sleepDao())
    }
}
