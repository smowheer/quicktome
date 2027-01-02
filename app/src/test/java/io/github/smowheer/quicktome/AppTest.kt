package io.github.smowheer.quicktome

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-420dpi")
class AppTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val store get() = NoteStore.get(RuntimeEnvironment.getApplication())
    private val today = LocalDate.now()

    @After
    fun close() = NoteStore.closeForTest()

    private fun add(text: String, notebook: Long = NoteStore.INBOX): Long =
        rule.runOnUiThread<Long> { store.addNote(text, notebook) }

    private fun tap(text: String) = rule.onNodeWithText(text).performClick()

    private fun showList(name: String) =
        rule.onNode(hasText(name) and isSelectable()).performClick()

    private fun tapIcon(description: String) =
        rule.onNodeWithContentDescription(description).performClick()

    @Test
    fun installed_version_is_shown() {
        val app = RuntimeEnvironment.getApplication()
        val version = app.packageManager.getPackageInfo(app.packageName, 0).versionName
        assertTrue(version!!.matches(Regex("\\d+\\.\\d+\\.\\d+")))
        rule.onNodeWithText("quicktome $version").assertIsDisplayed()
        add("Buy milk")
        rule.onNodeWithText("quicktome $version").assertIsDisplayed()
    }

    @Test
    fun opening_a_notebook_shows_its_notes() {
        val projects = rule.runOnUiThread<Long> { store.addNotebook("Projects") }
        add("App idea", projects)
        add("Buy milk")
        showList("Projects")
        rule.onNodeWithText("App idea").assertIsDisplayed()
        rule.onAllNodesWithText("Buy milk").assertCountEquals(0)
    }

    @Test
    fun refiles_from_the_inbox_and_can_undo_it() {
        val projects = rule.runOnUiThread<Long> { store.addNotebook("Projects") }
        val id = add("App idea")
        showList("Inbox 1")
        tapIcon("Move to notebook")
        rule.onAllNodesWithText("Projects")[1].performClick()
        rule.waitForIdle()
        assertEquals(projects, store.note(id)?.notebookId)
        assertTrue(store.notesIn(NoteStore.INBOX).isEmpty())
        rule.onAllNodesWithText("App idea").assertCountEquals(0)
        tap("Undo")
        rule.onNodeWithText("App idea").assertIsDisplayed()
    }

    @Test
    fun done_note_can_be_deleted_by_hand() {
        val id = add("Trash")
        showList("Inbox 1")
        tapIcon("Mark as done")
        rule.waitForIdle()
        assertTrue(store.note(id)!!.done)
        tapIcon("Delete")
        rule.waitForIdle()
        assertNull(store.note(id))
    }

    @Test
    fun date_can_be_removed() {
        val id = add("Someday")
        tapIcon("Reschedule")
        tap("No date")
        rule.waitForIdle()
        assertNull(store.note(id)?.scheduled)
    }

    @Test
    fun edited_text_is_saved_on_leaving() {
        val id = add("Buy milk")
        tap("Buy milk")
        rule.onNode(hasSetTextAction()).performTextReplacement("Buy oat milk")
        tapIcon("Back")
        rule.waitForIdle()
        assertEquals("Buy oat milk", store.note(id)?.text)
    }

    @Test
    fun long_note_is_finished_with_the_button_at_the_bottom() {
        val id = add("Buy milk")
        val long = (1..60).joinToString("\n") { "Line $it" }
        tap("Buy milk")
        rule.onNode(hasSetTextAction()).performTextReplacement(long)
        val save = rule.onNodeWithText("Save").assertIsDisplayed().getUnclippedBoundsInRoot()
        val text = rule.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()
        val screen = rule.onRoot().getUnclippedBoundsInRoot()
        assertTrue(save.top >= text.bottom)
        assertTrue(screen.bottom - save.bottom < 32.dp)
        tap("Save")
        rule.waitForIdle()
        assertEquals(long, store.note(id)?.text)
        rule.onNode(hasText("Today") and isSelectable()).assertIsDisplayed()
    }

    private fun repeatOf(choose: () -> Unit): Repeat? {
        val id = add("Routine")
        tap("Routine")
        tap("Repeat")
        rule.waitForIdle()
        choose()
        rule.waitForIdle()
        return store.note(id)?.repeat
    }

    private fun rule(name: String) =
        repeatOf { rule.onNodeWithText(name).performScrollTo().performClick() }

    @Test
    fun can_repeat_daily() = assertEquals(Repeat.Daily, rule("Daily"))

    @Test
    fun can_repeat_weekly() =
        assertEquals(Repeat.Weekdays(setOf(today.dayOfWeek)), rule("Weekly"))

    @Test
    fun can_repeat_monthly_on_a_fixed_day() =
        assertEquals(Repeat.Monthly(today.dayOfMonth), rule("Monthly"))

    @Test
    fun can_repeat_yearly() = assertEquals(Repeat.Yearly(MonthDay.from(today)), rule("Yearly"))

    @Test
    fun can_repeat_on_chosen_weekdays() {
        val wanted = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        val repeat = repeatOf {
            tap("On chosen days…")
            rule.waitForIdle()
            // The dialog starts with the weekday of the note's date.
            val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            DayOfWeek.entries.filter { (it in wanted) != (it == today.dayOfWeek) }
                .forEach { tap(names[it.value - 1]) }
            rule.onNode(hasText("Save") and hasAnyAncestor(isDialog())).performClick()
        }
        assertEquals(Repeat.Weekdays(wanted), repeat)
    }
}
