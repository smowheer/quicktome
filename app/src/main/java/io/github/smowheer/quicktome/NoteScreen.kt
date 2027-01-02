package io.github.smowheer.quicktome

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay

/** One note in full. Every change is saved without asking. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreen(
    store: NoteStore,
    note: Note,
    withUndo: (Note, String, () -> Unit) -> Unit,
    onClose: () -> Unit,
) {
    var text by rememberSaveable(note.id) { mutableStateOf(note.text) }
    // Read once, and not again for every letter typed.
    val notebook = remember(note.notebookId) {
        store.notebooks().find { it.id == note.notebookId }?.name
    }
    var choosingDate by remember { mutableStateOf(false) }
    var choosingRepeat by remember { mutableStateOf(false) }
    var choosingNotebook by remember { mutableStateOf(false) }

    // An emptied note keeps its last text; deleting has its own button.
    val saveText = { if (text.isNotBlank() && text != note.text) store.setText(note.id, text) }
    val currentSaveText by rememberUpdatedState(saveText)
    LaunchedEffect(text) {
        delay(300)
        currentSaveText()
    }
    DisposableEffect(note.id) { onDispose { currentSaveText() } }

    // Saves first, so that undoing brings back the text as it was typed last.
    val closeWith: ((Note) -> Unit) -> Unit = { action ->
        saveText()
        onClose()
        store.note(note.id)?.let(action)
    }

    BackHandler(onBack = onClose)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onClose) { Icon(R.drawable.ic_back, "Back") } },
                actions = {
                    IconButton({ closeWith { toggleDone(store, it, withUndo) } }) {
                        if (note.done) Icon(R.drawable.ic_done, "Mark as to-do")
                        else Icon(R.drawable.ic_circle, "Mark as done")
                    }
                    IconButton({
                        closeWith { withUndo(it, "Deleted") { store.delete(it.id) } }
                    }) { Icon(R.drawable.ic_delete, "Delete") }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).consumeWindowInsets(padding).imePadding()) {
            TextField(
                value = text,
                onValueChange = { text = it },
                keyboardOptions =
                    KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
            HorizontalDivider()
            Choice("Date", note.scheduled.label()) { choosingDate = true }
            Choice("Repeat", note.repeat?.label() ?: "Never") { choosingRepeat = true }
            Choice("Notebook", notebook) {
                choosingNotebook = true
            }
            // At the bottom, so that it is next to the keyboard while typing.
            Button(
                onClick = onClose,
                modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp, vertical = 8.dp),
            ) { Text("Save") }
        }
    }

    if (choosingDate) {
        DateSheet(note.scheduled, { choosingDate = false }) { store.schedule(note.id, it) }
    }
    if (choosingRepeat) {
        RepeatSheet(note, { choosingRepeat = false }) { store.setRepeat(note.id, it) }
    }
    if (choosingNotebook) {
        NotebookSheet(store, note, { choosingNotebook = false }) { store.move(note.id, it.id) }
    }
}

/** Offers the rules for the note's date: for the 1st, every month on day 1. */
@Composable
private fun RepeatSheet(note: Note, onDismiss: () -> Unit, onRepeat: (Repeat?) -> Unit) {
    val date = note.scheduled ?: LocalDate.now()
    var choosingDays by remember { mutableStateOf(false) }
    if (choosingDays) {
        val current = (note.repeat as? Repeat.Weekdays)?.days ?: setOf(date.dayOfWeek)
        WeekdaysDialog(current, onDismiss) { onRepeat(Repeat.Weekdays(it)) }
        return
    }
    ChoiceSheet(onDismiss) {
        @Composable
        fun rule(title: String, repeat: Repeat?) = Choice(title, repeat?.label()) {
            onDismiss()
            onRepeat(repeat)
        }
        rule("Never", null)
        rule("Daily", Repeat.Daily)
        rule("Weekly", Repeat.Weekdays(setOf(date.dayOfWeek)))
        Choice("On chosen days…") { choosingDays = true }
        rule("Monthly", Repeat.Monthly(date.dayOfMonth))
        rule("Yearly", Repeat.Yearly(MonthDay.from(date)))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WeekdaysDialog(
    current: Set<DayOfWeek>,
    onDismiss: () -> Unit,
    onDays: (Set<DayOfWeek>) -> Unit,
) {
    var days by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repeat on") },
        text = {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = day in days,
                        onClick = { days = if (day in days) days - day else days + day },
                        label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onDays(days)
                },
                enabled = days.isNotEmpty(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}
