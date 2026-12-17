package com.example.sleeptrack.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Una notte di sonno salvata nel database.
 * La data è unica: salvando due volte lo stesso giorno, il dato viene sostituito.
 */
@Entity(
    tableName = "sleep_entries",
    indices = [Index(value = ["dateEpochDay"], unique = true)]
)
data class SleepEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,   // data della notte (LocalDate.toEpochDay)
    val hours: Float,         // ore di sonno, a passi di 0,5
    val quality: Int          // qualità da 1 a 5
)
