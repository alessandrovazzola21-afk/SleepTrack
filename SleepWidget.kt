package com.example.sleeptrack.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.sleeptrack.MainActivity
import com.example.sleeptrack.data.SleepEntry
import com.example.sleeptrack.data.SleepRepository
import com.example.sleeptrack.data.WeeklySummary
import com.example.sleeptrack.util.formatDate
import com.example.sleeptrack.util.formatNumber

/** Widget Home: ultima notte + media settimanale. Il tocco apre l'app. */
class SleepWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Leggo i dati PRIMA di disegnare il widget
        val repository = SleepRepository.from(context)
        val last = repository.getLastEntry()
        val summary = repository.getWeeklySummary()

        provideContent {
            WidgetContent(last, summary)
        }
    }
}

// Colori fissi (leggibili sia in tema chiaro che scuro)
private val Background = ColorProvider(Color(0xFF1E2A4A))
private val TextColor = ColorProvider(Color.White)

@Composable
private fun WidgetContent(last: SleepEntry?, summary: WeeklySummary) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Background)
            .cornerRadius(16.dp)
            .padding(12.dp)
            // Tocco sul widget = apre MainActivity
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Text(
            text = "SleepTrack",
            style = TextStyle(color = TextColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        )
        Spacer(GlanceModifier.height(6.dp))

        if (last == null) {
            Text(
                text = "Nessun dato. Tocca per registrare la prima notte.",
                style = TextStyle(color = TextColor, fontSize = 14.sp)
            )
        } else {
            Text(
                text = "Ultima notte (${formatDate(last.dateEpochDay)})",
                style = TextStyle(color = TextColor, fontSize = 12.sp)
            )
            Text(
                text = "${formatNumber(last.hours.toDouble())} h · qualità ${last.quality}/5",
                style = TextStyle(color = TextColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(GlanceModifier.height(8.dp))
            Text(
                text = "Media 7 giorni",
                style = TextStyle(color = TextColor, fontSize = 12.sp)
            )
            Text(
                text = if (summary.count == 0) "—"
                else "${formatNumber(summary.avgHours)} h · qualità ${formatNumber(summary.avgQuality)}/5",
                style = TextStyle(color = TextColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            )
        }
    }
}
