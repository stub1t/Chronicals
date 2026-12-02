package io.github.stub1t.chronicals.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.stub1t.chronicals.R
import io.github.stub1t.chronicals.data.EntryType
import io.github.stub1t.chronicals.data.Medication
import io.github.stub1t.chronicals.ui.localize

/**
 * What was taken for a symptom. Each pick is stored as one text in the log's `relief` list ("Ibuprofen 400 mg"),
 * the format the report, the analysis and the search already read. Own medicines are kept in the type's extra
 * options under [RELIEF_KEY], own doses under [Relief.doseKey], so they are offered again on other days.
 */
object Relief {
    /** Painkillers offered for every symptom except allergies, with their usual single doses. */
    val PRESETS: Map<String, List<String>> = linkedMapOf(
        "Ibuprofen" to listOf("200 mg", "400 mg", "600 mg", "800 mg"),
        "Paracetamol" to listOf("500 mg", "1000 mg"),
        // Triptans differ a lot in dose (2.5 mg to 100 mg), so the doses come from what the user enters.
        "Triptan" to emptyList(),
    )

    private const val DOSE_PREFIX = "relief_dose:"

    fun doseKey(name: String) = DOSE_PREFIX + name

    /** The medicine a dose key belongs to, or null for other keys. */
    fun doseOwner(key: String): String? = key.takeIf { it.startsWith(DOSE_PREFIX) }?.removePrefix(DOSE_PREFIX)

    /** A plain number is taken as milligrams; anything else is kept as typed. */
    fun normalizeDose(typed: String): String {
        val trimmed = typed.trim()
        return if (Regex("""\d+([.,]\d+)?""").matches(trimmed)) "$trimmed mg" else trimmed
    }

    fun label(name: String, dose: String?): String = if (dose.isNullOrBlank()) name else "$name $dose"

    fun medicationDose(med: Medication): String? =
        listOfNotNull(med.dosage?.takeIf { it.isNotBlank() }, med.unit?.takeIf { it.isNotBlank() }).joinToString(" ").ifEmpty { null }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReliefField(
    type: EntryType,
    medications: List<Medication>,
    relief: List<String>,
    color: Color,
    onChange: (List<String>) -> Unit,
    onAddOption: (String, String) -> Unit,
) {
    var adding by remember { mutableStateOf(false) }
    val title = stringResource(if (type.id == "builtin-allergy") R.string.log_relief else R.string.log_painkillers)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label(title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (item in relief) InputChip(
                selected = true,
                onClick = { onChange(relief - item) },
                label = { Text(localize(item)) },
                trailingIcon = { Icon(Icons.Outlined.Close, stringResource(R.string.log_relief_remove, localize(item)), Modifier.size(16.dp)) },
            )
            FilterChip(selected = false, onClick = { adding = true }, label = { Text("+ " + stringResource(R.string.log_relief_add)) })
        }
    }
    if (adding) ReliefDialog(type, medications, title, color, onDismiss = { adding = false }, onAddOption = onAddOption) { picked ->
        adding = false
        if (picked !in relief) onChange(relief + picked)
    }
}

@Composable
private fun ReliefDialog(
    type: EntryType,
    medications: List<Medication>,
    title: String,
    color: Color,
    onDismiss: () -> Unit,
    onAddOption: (String, String) -> Unit,
    onPick: (String) -> Unit,
) {
    val active = medications.filter { it.isActive }
    val presets = if (type.id == "builtin-allergy") emptyMap() else Relief.PRESETS
    val names = (presets.keys + active.map { it.name } + type.extraOptions[RELIEF_KEY].orEmpty()).distinct()
    // Names and doses added in this dialog show at once, before the diary reloads the type.
    var addedNames by remember { mutableStateOf(emptyList<String>()) }
    var addedDoses by remember { mutableStateOf(emptyMap<String, List<String>>()) }
    var name by remember { mutableStateOf<String?>(null) }
    var dose by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val nameOptions = (names + addedNames).distinct()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label(stringResource(R.string.log_relief_medicine))
                    Chips(null, nameOptions, color, picked = { it == name },
                        onPick = { name = if (name == it) null else it; dose = null },
                        onAddOption = { _, typed -> onAddOption(RELIEF_KEY, typed); addedNames = addedNames + typed },
                        onAdded = { name = it; dose = null },
                        addLabel = stringResource(R.string.log_relief_placeholder), capitalize = false)
                }
                name?.let { picked ->
                    val doses = (presets[picked].orEmpty() + active.filter { it.name == picked }.mapNotNull(Relief::medicationDose) +
                        type.extraOptions[Relief.doseKey(picked)].orEmpty() + addedDoses[picked].orEmpty()).distinct()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Label(stringResource(R.string.log_relief_dose))
                        Chips(null, doses, color, picked = { it == dose },
                            onPick = { dose = if (dose == it) null else it },
                            onAddOption = { _, typed ->
                                val own = Relief.normalizeDose(typed)
                                if (own.isNotEmpty() && own !in doses) {
                                    onAddOption(Relief.doseKey(picked), own)
                                    addedDoses = addedDoses + (picked to addedDoses[picked].orEmpty() + own)
                                }
                            },
                            onAdded = { dose = Relief.normalizeDose(it) },
                            addLabel = stringResource(R.string.log_relief_dose_placeholder), capitalize = false)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { name?.let { onPick(Relief.label(it, dose)) } }, enabled = name != null) { Text(stringResource(R.string.log_relief_add)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
