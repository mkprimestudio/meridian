package app.meridian.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.meridian.Zones

data class MeridianState(
    val cities: List<Zones.City>,
    val nowMillis: Long
)

val GREEN = Color(0xFF3F7A54)
val AMBER = Color(0xFFB8862F)
val NIGHT = Color(0xFF2B3038)

fun cellColor(hour: Int): Color = when {
    hour in Zones.WORK_START until Zones.WORK_END -> GREEN
    hour in 7..8 || hour in 17..21 -> AMBER
    else -> NIGHT
}

fun summaryLine(cities: List<Zones.City>, slots: List<Zones.Slot>): String {
    if (cities.isEmpty()) return "Pick a city to start."
    val full = Zones.fullOverlaps(slots)
    if (full.isNotEmpty()) {
        return "Everyone is inside 9–5 at " + full.joinToString(", ") { Zones.rangeLabel(it) } + " in ${cities.first().name}."
    }
    val best = Zones.bestPartial(slots)
    if (best.isEmpty()) return "No hour works for everyone. Try dropping a city."
    val most = slots.maxOf { it.awake }
    return "No full overlap. Best window is " + best.joinToString(", ") { Zones.rangeLabel(it) } +
        " in ${cities.first().name} — $most of ${cities.size} awake."
}

@Composable
fun MeridianApp(accent: Color) {
    val presets = remember { Zones.presets() }
    var state by remember {
        mutableStateOf(
            MeridianState(
                cities = listOf(presets[0], presets[1], presets[9]),
                nowMillis = System.currentTimeMillis()
            )
        )
    }
    MeridianScreen(
        state = state,
        presets = presets,
        accent = accent,
        onToggle = { city ->
            val has = state.cities.any { it.zoneId == city.zoneId }
            state = state.copy(cities = if (has) state.cities.filterNot { it.zoneId == city.zoneId } else state.cities + city)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeridianScreen(
    state: MeridianState,
    presets: List<Zones.City>,
    accent: Color,
    onToggle: (Zones.City) -> Unit
) {
    val slots = remember(state.cities, state.nowMillis) {
        Zones.grid(state.cities, Zones.dayStart(state.cities.firstOrNull()?.zoneId ?: "UTC", state.nowMillis))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(12.dp))
            Text("Meridian", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(6.dp))
        Text("Pick the cities on the call, see which hour works.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))

        FamilyCard(accentBar = accent) {
            SectionLabel("Cities")
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { city ->
                    FamilyChip(
                        text = city.name,
                        selected = state.cities.any { it.zoneId == city.zoneId },
                        onClick = { onToggle(city) }
                    )
                }
            }
        }

        if (state.cities.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            FamilyCard(accentBar = accent) {
                SectionLabel("Overlap")
                Spacer(Modifier.height(6.dp))
                Text(summaryLine(state.cities, slots), style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(12.dp))
                HourGrid(cities = state.cities, slots = slots)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Legend(GREEN, "9–5")
                    Legend(AMBER, "early/late")
                    Legend(NIGHT, "night")
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Times come from the phone's own time-zone database. No internet, no account.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun HourGrid(cities: List<Zones.City>, slots: List<Zones.Slot>) {
    val labelStyle = MaterialTheme.typography.bodySmall
    Column(Modifier.fillMaxWidth()) {
        // hour ruler: eight labels, three hours apart, each spanning three cells
        Row(Modifier.fillMaxWidth().padding(start = 62.dp)) {
            repeat(8) { block ->
                Box(Modifier.weight(1f)) {
                    Text(
                        text = Zones.hourLabel(slots.getOrNull(block * 3)?.referenceHour ?: block * 3),
                        style = labelStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        cities.forEachIndexed { index, city ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = city.name,
                    style = labelStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.width(62.dp)
                )
                repeat(24) { hour ->
                    val local = slots.getOrNull(hour)?.hours?.getOrNull(index) ?: hour
                    Box(
                        Modifier
                            .weight(1f)
                            .height(16.dp)
                            .padding(horizontal = 0.5.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                            .background(cellColor(local))
                    )
                }
            }
        }
    }
}
