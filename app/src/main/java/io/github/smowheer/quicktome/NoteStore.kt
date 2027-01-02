package io.github.smowheer.quicktome

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

data class Notebook(val id: Long, val name: String)

data class Note(
    val id: Long,
    val notebookId: Long,
    val text: String,
    val done: Boolean,
    val scheduled: LocalDate?,
    val repeat: Repeat?,
    /** Goes up with every note that arrives in a notebook, so the highest is on top. */
    val position: Long,
)

/**
 * All notes and notebooks, in one SQLite database. Used from the main thread only:
 * the data is small, and a saved note is on disk before the screen closes.
 */
class NoteStore private constructor(private val context: Context) :
    SQLiteOpenHelper(context, "quicktome.db", null, 2) {

    private val listeners = mutableSetOf<() -> Unit>()

    override fun onConfigure(db: SQLiteDatabase) = db.setForeignKeyConstraintsEnabled(true)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE notebooks (id INTEGER PRIMARY KEY, name TEXT NOT NULL)")
        db.execSQL(
            """CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                notebook_id INTEGER NOT NULL REFERENCES notebooks(id),
                text TEXT NOT NULL,
                done INTEGER NOT NULL DEFAULT 0,
                scheduled TEXT,
                repeat TEXT,
                position INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL("INSERT INTO notebooks (id, name) VALUES ($INBOX, 'Inbox')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Version 1 sorted notebooks by ID, so this keeps every note in its place.
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE notes ADD COLUMN position INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE notes SET position = id")
        }
    }

    fun addListener(listener: () -> Unit) {
        listeners += listener
    }

    fun removeListener(listener: () -> Unit) {
        listeners -= listener
    }

    private fun changed() {
        listeners.toList().forEach { it() }
        TodayWidget.updateAll(context)
    }

    /** The inbox first, then the others by name. */
    fun notebooks(): List<Notebook> = readableDatabase
        .rawQuery(
            "SELECT id, name FROM notebooks ORDER BY id != $INBOX, name COLLATE NOCASE",
            null,
        )
        .toList { Notebook(getLong(0), getString(1)) }

    fun addNotebook(name: String): Long {
        val id = writableDatabase.insertOrThrow(
            "notebooks", null, ContentValues().apply { put("name", name.trim()) }
        )
        changed()
        return id
    }

    fun renameNotebook(id: Long, name: String) {
        writableDatabase.update(
            "notebooks", ContentValues().apply { put("name", name.trim()) }, "id = $id", null
        )
        changed()
    }

    fun note(id: Long): Note? = notes("id = $id").firstOrNull()

    /** To-dos first, then done notes. In both, the note that arrived here last is on top. */
    fun notesIn(notebookId: Long): List<Note> =
        notes("notebook_id = $notebookId", orderBy = "done, position DESC")

    /**
     * Open to-dos scheduled for [today] or earlier, the newest first. Refiling does not
     * move them around in this list. ISO dates sort as text.
     */
    fun dueNotes(today: LocalDate = LocalDate.now()): List<Note> =
        notes("done = 0 AND scheduled <= '$today'")

    private fun notes(where: String, orderBy: String = "id DESC"): List<Note> = readableDatabase
        .rawQuery(
            "SELECT id, notebook_id, text, done, scheduled, repeat, position FROM notes " +
                "WHERE $where ORDER BY $orderBy",
            null,
        )
        .toList {
            Note(
                id = getLong(0),
                notebookId = getLong(1),
                text = getString(2),
                done = getInt(3) != 0,
                scheduled = getString(4)?.let(LocalDate::parse),
                repeat = getString(5)?.let(Repeat::decode),
                position = getLong(6),
            )
        }

    fun addNote(
        text: String,
        notebookId: Long = INBOX,
        scheduled: LocalDate? = LocalDate.now(),
    ): Long {
        val values = ContentValues().apply {
            put("text", text.trim())
            put("notebook_id", notebookId)
            put("scheduled", scheduled?.toString())
            put("position", topPosition())
        }
        val id = writableDatabase.insertOrThrow("notes", null, values)
        changed()
        return id
    }

    fun setText(id: Long, text: String) = update(id) { put("text", text.trim()) }

    /** Puts the note on top of the other notebook, like a new one. */
    fun move(id: Long, notebookId: Long) = update(id) {
        put("notebook_id", notebookId)
        put("position", topPosition())
    }

    private fun topPosition(): Long = readableDatabase
        .rawQuery("SELECT COALESCE(MAX(position), 0) + 1 FROM notes", null)
        .toList { getLong(0) }
        .single()

    /** Moves one occurrence. A routine keeps its rule; without a date it can not repeat. */
    fun schedule(id: Long, date: LocalDate?) = update(id) {
        put("scheduled", date?.toString())
        if (date == null) putNull("repeat")
    }

    /** Sets the rule, and moves the date on to the first day that the rule names. */
    fun setRepeat(id: Long, repeat: Repeat?, today: LocalDate = LocalDate.now()) {
        val note = note(id) ?: return
        update(id) {
            put("repeat", repeat?.encode())
            if (repeat != null) {
                put("scheduled", repeat.onOrAfter(note.scheduled ?: today).toString())
            }
        }
    }

    /** A plain to-do is marked done where it is; a routine moves on to its next day. */
    fun complete(id: Long, today: LocalDate = LocalDate.now()) {
        val note = note(id) ?: return
        if (note.done) return
        update(id) {
            if (note.repeat == null) {
                put("done", 1)
            } else {
                put("scheduled", note.repeat.nextDue(note.scheduled ?: today, today).toString())
            }
        }
    }

    fun reopen(id: Long) = update(id) { put("done", 0) }

    fun delete(id: Long) {
        writableDatabase.delete("notes", "id = $id", null)
        changed()
    }

    /** Puts a note back exactly as it was, also after it was deleted. */
    fun restore(note: Note) {
        val values = ContentValues().apply {
            put("id", note.id)
            put("notebook_id", note.notebookId)
            put("text", note.text)
            put("done", if (note.done) 1 else 0)
            put("scheduled", note.scheduled?.toString())
            put("repeat", note.repeat?.encode())
            put("position", note.position)
        }
        writableDatabase.replaceOrThrow("notes", null, values)
        changed()
    }

    private fun update(id: Long, change: ContentValues.() -> Unit) {
        writableDatabase.update("notes", ContentValues().apply(change), "id = $id", null)
        changed()
    }

    private fun <T> Cursor.toList(read: Cursor.() -> T): List<T> = use {
        buildList { while (moveToNext()) add(read()) }
    }

    companion object {
        const val INBOX = 1L

        private var instance: NoteStore? = null

        fun get(context: Context): NoteStore =
            instance ?: NoteStore(context.applicationContext).also { instance = it }

        /** Forgets the open database, as when the app's process ends. */
        internal fun closeForTest() {
            instance?.close()
            instance = null
        }
    }
}
