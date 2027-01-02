package io.github.smowheer.quicktome

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class NoteStoreTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val store get() = NoteStore.get(context)
    private val today = LocalDate.now()

    @After
    fun close() = NoteStore.closeForTest()

    @Test
    fun inbox_is_there_from_the_start() =
        assertEquals(listOf(Notebook(NoteStore.INBOX, "Inbox")), store.notebooks())

    @Test
    fun several_notebooks_can_be_created_and_named() {
        store.addNotebook("Projects")
        val books = store.addNotebook("Boks")
        store.renameNotebook(books, "Books")
        assertEquals(listOf("Inbox", "Books", "Projects"), store.notebooks().map { it.name })
    }

    @Test
    fun note_survives_closing_the_app() {
        val id = store.addNote("Buy milk")
        val before = store.note(id)
        NoteStore.closeForTest()
        assertEquals("Buy milk", store.note(id)?.text)
        assertEquals(before, store.note(id))
    }

    @Test
    fun new_note_is_an_open_todo_in_the_inbox_for_today() {
        val note = store.note(store.addNote("Buy milk"))!!
        assertEquals(NoteStore.INBOX, note.notebookId)
        assertFalse(note.done)
        assertEquals(today, note.scheduled)
        assertEquals(listOf(note), store.dueNotes())
    }

    @Test
    fun removing_the_date_takes_a_note_out_of_today() {
        val id = store.addNote("Someday")
        store.schedule(id, null)
        assertNull(store.note(id)?.scheduled)
        assertTrue(store.dueNotes().isEmpty())
        assertEquals(1, store.notesIn(NoteStore.INBOX).size)
    }

    @Test
    fun overdue_notes_are_due_and_later_ones_are_not() {
        val overdue = store.addNote("Overdue", scheduled = today.minusDays(3))
        store.addNote("Later", scheduled = today.plusDays(1))
        assertEquals(listOf(overdue), store.dueNotes().map { it.id })
    }

    @Test
    fun done_note_stays_in_its_notebook() {
        val projects = store.addNotebook("Projects")
        val id = store.addNote("Idea", projects)
        store.complete(id)
        assertTrue(store.notesIn(projects).single().done)
        assertTrue(store.dueNotes().isEmpty())
    }

    @Test
    fun completed_routine_moves_on_to_its_next_day() {
        val id = store.addNote("Rent", scheduled = LocalDate.parse("2027-01-01"))
        store.setRepeat(id, Repeat.Monthly(1))
        store.complete(id, today = LocalDate.parse("2027-01-07"))
        val note = store.note(id)!!
        assertEquals(LocalDate.parse("2027-02-01"), note.scheduled)
        assertFalse(note.done)
        assertEquals(Repeat.Monthly(1), note.repeat)
    }

    @Test
    fun setting_a_rule_moves_the_date_to_a_day_it_names() {
        // 5 January 2027 is a Tuesday.
        val id = store.addNote("Sport", scheduled = LocalDate.parse("2027-01-05"))
        store.setRepeat(id, Repeat.decode("W:1,3,5"))
        assertEquals(LocalDate.parse("2027-01-06"), store.note(id)?.scheduled)
    }

    private fun textsIn(notebook: Long) = store.notesIn(notebook).map { it.text }

    @Test
    fun new_and_refiled_notes_go_on_top_of_their_notebook() {
        val projects = store.addNotebook("Projects")
        val old = store.addNote("Old idea")
        store.addNote("First", projects)
        store.addNote("Second", projects)
        assertEquals(listOf("Second", "First"), textsIn(projects))
        store.move(old, projects)
        assertEquals(listOf("Old idea", "Second", "First"), textsIn(projects))
        store.addNote("Newest", projects)
        assertEquals(listOf("Newest", "Old idea", "Second", "First"), textsIn(projects))
    }

    @Test
    fun undoing_a_refile_puts_the_note_back_in_its_place() {
        val projects = store.addNotebook("Projects")
        store.addNote("First")
        val note = store.note(store.addNote("Second"))!!
        store.addNote("Third")
        store.move(note.id, projects)
        store.restore(note)
        assertEquals(listOf("Third", "Second", "First"), textsIn(NoteStore.INBOX))
    }

    @Test
    fun update_from_the_first_version_keeps_notes_and_their_order() {
        val file = context.getDatabasePath("quicktome.db").apply { parentFile!!.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            db.execSQL("CREATE TABLE notebooks (id INTEGER PRIMARY KEY, name TEXT NOT NULL)")
            db.execSQL(
                "CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "notebook_id INTEGER NOT NULL REFERENCES notebooks(id), text TEXT NOT NULL, " +
                    "done INTEGER NOT NULL DEFAULT 0, scheduled TEXT, repeat TEXT)"
            )
            db.execSQL("INSERT INTO notebooks VALUES (1, 'Inbox'), (2, 'Projects')")
            db.execSQL("INSERT INTO notes VALUES (1, 1, 'Old', 0, '2027-01-01', 'M:1')")
            db.execSQL("INSERT INTO notes VALUES (2, 2, 'First', 0, NULL, NULL)")
            db.execSQL("INSERT INTO notes VALUES (3, 2, 'Second', 0, NULL, NULL)")
            db.version = 1
        }
        assertEquals(listOf("Second", "First"), textsIn(2))
        assertEquals(Repeat.Monthly(1), store.note(1)?.repeat)
        store.move(1, 2)
        assertEquals(listOf("Old", "Second", "First"), textsIn(2))
    }

    @Test
    fun deleted_note_can_be_restored() {
        val id = store.addNote("Oops")
        val note = store.note(id)!!
        store.delete(id)
        assertNull(store.note(id))
        store.restore(note)
        assertEquals(note, store.note(id))
    }
}
