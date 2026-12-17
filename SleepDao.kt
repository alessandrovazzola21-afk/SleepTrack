package com.example.sleeptrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Query sul database: i Flow si aggiornano da soli quando i dati cambiano. */
@Dao
interface SleepDao {

    // Inserisce o sostituisce la notte (se la data esiste già)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: SleepEntry)

    // Ultime notti, dalla più recente
    @Query("SELECT * FROM sleep_entries ORDER BY dateEpochDay DESC LIMIT :limit")
    fun observeLatest(limit: Int): Flow<List<SleepEntry>>

    // Notti a partire da un certo giorno (per la media settimanale)
    @Query("SELECT * FROM sleep_entries WHERE dateEpochDay >= :fromDay ORDER BY dateEpochDay DESC")
    fun observeSince(fromDay: Long): Flow<List<SleepEntry>>

    // Versioni "una tantum" usate dal widget
    @Query("SELECT * FROM sleep_entries ORDER BY dateEpochDay DESC LIMIT 1")
    suspend fun getLatest(): SleepEntry?

    @Query("SELECT * FROM sleep_entries WHERE dateEpochDay >= :fromDay")
    suspend fun getSince(fromDay: Long): List<SleepEntry>
}
