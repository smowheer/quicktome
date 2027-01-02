package io.github.smowheer.quicktome

import android.graphics.Insets
import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.EditText
import android.widget.TextView
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.android.controller.ActivityController
import org.robolectric.shadows.ShadowPopupMenu

@RunWith(RobolectricTestRunner::class)
class CaptureActivityTest {
    private val store get() = NoteStore.get(RuntimeEnvironment.getApplication())

    private fun open(): ActivityController<CaptureActivity> =
        Robolectric.buildActivity(CaptureActivity::class.java).setup()

    private val ActivityController<CaptureActivity>.input
        get() = get().findViewById<EditText>(R.id.capture_text)

    private fun ActivityController<CaptureActivity>.click(id: Int) {
        get().findViewById<View>(id).performClick()
    }

    private fun choose(title: String) {
        val menu = ShadowPopupMenu.getLatestPopupMenu().menu
        val item = (0 until menu.size()).map(menu::getItem).first { it.title == title }
        assertTrue(menu.performIdentifierAction(item.itemId, 0))
    }

    @After
    fun close() = NoteStore.closeForTest()

    @Test
    fun opens_ready_to_type() = assertTrue(open().input.hasFocus())

    @Test
    fun saves_with_only_text() {
        val screen = open()
        screen.input.setText("Buy milk")
        screen.click(R.id.capture_save)
        assertTrue(screen.get().isFinishing)
        val note = store.notesIn(NoteStore.INBOX).single()
        assertEquals("Buy milk", note.text)
        assertEquals(LocalDate.now(), note.scheduled)
    }

    @Test
    fun save_stays_above_the_keyboard_for_a_long_note() {
        val screen = open()
        screen.input.setText((1..60).joinToString("\n") { "Line $it" })
        val root = screen.get().findViewById<View>(R.id.capture_root)
        val keyboard = 700
        root.dispatchApplyWindowInsets(
            WindowInsets.Builder()
                .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, keyboard))
                .build()
        )
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1600, View.MeasureSpec.EXACTLY),
        )
        root.layout(0, 0, 1080, 1600)

        fun bounds(id: Int) = Rect().also {
            val view = screen.get().findViewById<View>(id)
            view.getDrawingRect(it)
            (root as ViewGroup).offsetDescendantRectToMyCoords(view, it)
        }
        val save = bounds(R.id.capture_save)
        val density = root.resources.displayMetrics.density
        assertTrue(save.top >= bounds(R.id.capture_text).bottom)
        assertTrue(save.bottom <= 1600 - keyboard)
        assertTrue(1600 - keyboard - save.bottom < 16 * density)
    }

    @Test
    fun saves_nothing_without_text() {
        open().click(R.id.capture_save)
        assertTrue(store.notesIn(NoteStore.INBOX).isEmpty())
    }

    @Test
    fun unsaved_text_is_there_the_next_time() {
        open().apply { input.setText("Half a thou") }.pause().stop().destroy()
        val again = open()
        assertEquals("Half a thou", again.input.text.toString())
        again.click(R.id.capture_save)
        again.pause().stop().destroy()
        assertEquals("", open().input.text.toString())
    }

    @Test
    fun another_notebook_and_no_date_can_be_chosen() {
        val projects = store.addNotebook("Projects")
        val screen = open()
        screen.input.setText("App idea")
        screen.click(R.id.capture_notebook)
        choose("Projects")
        screen.click(R.id.capture_date)
        choose("No date")
        assertEquals("No date", screen.get().findViewById<TextView>(R.id.capture_date).text)
        screen.click(R.id.capture_save)
        assertNull(store.notesIn(projects).single().scheduled)
    }
}
