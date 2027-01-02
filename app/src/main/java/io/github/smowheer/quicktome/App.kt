package io.github.smowheer.quicktome

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kotlinx.coroutines.launch

/** The list of today's to-dos. All other lists are notebooks, with their own IDs. */
private const val TODAY = 0L

@Composable
fun App(store: NoteStore, revision: Int, openNote: Long?, onOpen: (Long?) -> Unit) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var list by rememberSaveable { mutableStateOf(TODAY) }

    // Carries out a change right away, and offers to put the note back as it was.
    val withUndo: (Note, String, () -> Unit) -> Unit = { before, message, change ->
        change()
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(message, "Undo", duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) store.restore(before)
        }
    }

    val note = remember(revision, openNote) { openNote?.let(store::note) }
    if (note != null) {
        NoteScreen(store, note, withUndo, onClose = { onOpen(null) })
    } else {
        ListScreen(store, revision, snackbar, list, { list = it }, withUndo, onOpen)
    }
}

@Composable
private fun ListScreen(
    store: NoteStore,
    revision: Int,
    snackbar: SnackbarHostState,
    list: Long,
    onList: (Long) -> Unit,
    withUndo: (Note, String, () -> Unit) -> Unit,
    onOpen: (Long?) -> Unit,
) {
    val context = LocalContext.current
    val today = remember(revision) { LocalDate.now() }
    val notebooks = remember(revision) { store.notebooks() }
    val notes = remember(revision, list) {
        if (list == TODAY) store.dueNotes() else store.notesIn(list)
    }
    val waiting = remember(revision) { store.notesIn(NoteStore.INBOX).count { !it.done } }
    val version = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }
    var rescheduling by remember { mutableStateOf<Note?>(null) }
    var refiling by remember { mutableStateOf<Note?>(null) }
    var naming by remember { mutableStateOf<Notebook?>(null) }

    BackHandler(enabled = list != TODAY) { onList(TODAY) }

    Scaffold(
        topBar = {
            LazyRow(
                modifier = Modifier.statusBarsPadding().padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    FilterChip(list == TODAY, { onList(TODAY) }, { Text("Today") })
                }
                items(notebooks, key = { it.id }) {
                    val count = if (it.id == NoteStore.INBOX && waiting > 0) " $waiting" else ""
                    FilterChip(list == it.id, { onList(it.id) }, { Text(it.name + count) })
                }
                item {
                    IconButton({ naming = Notebook(0, "") }) { Icon(R.drawable.ic_add, "New notebook") }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { context.startActivity(Intent(context, CaptureActivity::class.java)) },
                icon = { Icon(R.drawable.ic_add, null) },
                text = { Text("New note") },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            // Room for scrolling the last note out from under the button.
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            notebooks.find { it.id == list && it.id != NoteStore.INBOX }?.let { notebook ->
                item(key = "name") {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            notebook.name,
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        IconButton({ naming = notebook }) {
                            Icon(R.drawable.ic_edit, "Rename notebook")
                        }
                    }
                }
            }
            if (notes.isEmpty()) {
                item(key = "empty") {
                    Box(Modifier.fillMaxWidth().fillParentMaxHeight(0.8f), Alignment.Center) {
                        Text(
                            if (list == TODAY) "Nothing left for today" else "No notes here",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            items(notes, key = { it.id }) { note ->
                NoteRow(
                    note = note,
                    today = today,
                    notebook = notebooks.find { it.id == note.notebookId }?.name
                        .takeIf { list == TODAY },
                    modifier = Modifier.animateItem(),
                    onOpen = { onOpen(note.id) },
                    onToggle = { toggleDone(store, note, withUndo) },
                    onReschedule = { rescheduling = note },
                    onRefile = { refiling = note },
                    onDelete = { withUndo(note, "Deleted") { store.delete(note.id) } },
                )
            }
            if (list == TODAY) {
                item(key = "version") {
                    Text(
                        "quicktome $version",
                        Modifier.fillMaxWidth().padding(24.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    rescheduling?.let { note ->
        DateSheet(note.scheduled, onDismiss = { rescheduling = null }) { date ->
            withUndo(note, "Moved to ${date.label()}") { store.schedule(note.id, date) }
        }
    }
    refiling?.let { note ->
        NotebookSheet(store, note, onDismiss = { refiling = null }) { target ->
            withUndo(note, "Moved to ${target.name}") { store.move(note.id, target.id) }
        }
    }
    naming?.let { notebook ->
        NameDialog(notebook.name, onDismiss = { naming = null }) { name ->
            if (notebook.id == 0L) onList(store.addNotebook(name))
            else store.renameNotebook(notebook.id, name)
        }
    }
}

fun toggleDone(store: NoteStore, note: Note, withUndo: (Note, String, () -> Unit) -> Unit) {
    if (note.done) {
        store.reopen(note.id)
        return
    }
    val message =
        if (note.repeat == null) "Done"
        else "Done, next ${note.repeat.nextDue(note.scheduled ?: LocalDate.now(), LocalDate.now()).label()}"
    withUndo(note, message) { store.complete(note.id) }
}

@Composable
private fun NoteRow(
    note: Note,
    today: LocalDate,
    notebook: String?,
    modifier: Modifier,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onReschedule: () -> Unit,
    onRefile: () -> Unit,
    onDelete: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onToggle) {
            if (note.done) Icon(R.drawable.ic_done, "Mark as to-do", muted)
            else Icon(R.drawable.ic_circle, "Mark as done", MaterialTheme.colorScheme.primary)
        }
        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
            Text(
                note.text,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                color = if (note.done) muted else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (note.done) TextDecoration.LineThrough else null,
            )
            val overdue = !note.done && note.scheduled != null && note.scheduled < today
            val details = listOfNotNull(
                notebook,
                note.scheduled?.label(today)?.takeIf { overdue || notebook == null },
                note.repeat?.label(),
            )
            if (!note.done && details.isNotEmpty()) {
                Text(
                    details.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (overdue) MaterialTheme.colorScheme.error else muted,
                )
            }
        }
        if (note.done) {
            IconButton(onDelete) { Icon(R.drawable.ic_delete, "Delete", muted) }
        } else {
            IconButton(onReschedule) { Icon(R.drawable.ic_calendar, "Reschedule", muted) }
            IconButton(onRefile) { Icon(R.drawable.ic_folder, "Move to notebook", muted) }
        }
    }
}

/** One tap moves the note to another day. */
@Composable
fun DateSheet(current: LocalDate?, onDismiss: () -> Unit, onDate: (LocalDate?) -> Unit) {
    val context = LocalContext.current
    ChoiceSheet(onDismiss) {
        fun choose(date: LocalDate?) {
            onDismiss()
            onDate(date)
        }
        Choice("Today") { choose(LocalDate.now()) }
        Choice("Tomorrow") { choose(tomorrow()) }
        Choice("Next week", nextWeek().label()) { choose(nextWeek()) }
        Choice("Pick date") {
            onDismiss()
            showDatePicker(context, current, onDate)
        }
        if (current != null) Choice("No date") { choose(null) }
    }
}

/** One tap moves the note to another notebook, also to a new one. */
@Composable
fun NotebookSheet(
    store: NoteStore,
    note: Note,
    onDismiss: () -> Unit,
    onNotebook: (Notebook) -> Unit,
) {
    var naming by remember { mutableStateOf(false) }
    if (naming) {
        NameDialog("", onDismiss) { onNotebook(Notebook(store.addNotebook(it), it)) }
        return
    }
    val targets = remember { store.notebooks().filter { it.id != note.notebookId } }
    ChoiceSheet(onDismiss) {
        targets.forEach {
            Choice(it.name) {
                onDismiss()
                onNotebook(it)
            }
        }
        Choice("New notebook…") { naming = true }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceSheet(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Fully open at once, so that no choice is hidden below the edge of the screen.
    ModalBottomSheet(onDismiss, sheetState = rememberModalBottomSheetState(true)) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding(), content = content)
    }
}

@Composable
fun Choice(title: String, detail: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 56.dp)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        if (detail != null) Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun NameDialog(name: String, onDismiss: () -> Unit, onName: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(name) }
    val focus = remember { FocusRequester() }
    val confirm = {
        if (text.isNotBlank()) {
            onDismiss()
            onName(text.trim())
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (name.isEmpty()) "New notebook" else "Rename notebook") },
        text = {
            OutlinedTextField(
                text,
                { text = it },
                Modifier.fillMaxWidth().focusRequester(focus),
                label = { Text("Name") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { confirm() }),
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = confirm,
                enabled = text.isNotBlank(),
            ) { Text(if (name.isEmpty()) "Create" else "Rename") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun Icon(
    drawable: Int,
    description: String?,
    tint: androidx.compose.ui.graphics.Color = androidx.compose.material3.LocalContentColor.current,
) = Icon(painterResource(drawable), description, tint = tint)
