package io.github.smowheer.quicktome

import android.app.Application
import android.app.DatePickerDialog
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.IntentFilter
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.widget.TextView
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowDialog

/** Taps the real widget layout; its taps go through the same intents as on a phone. */
@RunWith(RobolectricTestRunner::class)
class TodayWidgetTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val store get() = NoteStore.get(app)
    private val today = LocalDate.now()
    private var widgetId = 0

    @Before
    fun placeWidget() {
        widgetId = shadowOf(AppWidgetManager.getInstance(app))
            .createWidget(TodayWidget::class.java, R.layout.widget_today)
        // Robolectric does not find a manifest receiver that has no intent filter.
        app.registerReceiver(WidgetActionReceiver(), IntentFilter(), Context.RECEIVER_NOT_EXPORTED)
    }

    @After
    fun close() = NoteStore.closeForTest()

    private fun widget(): View {
        shadowOf(Looper.getMainLooper()).idle()
        // As the home screen does it: lists only work inside such a host view.
        val view = AppWidgetHostView(app)
        view.addView(TodayWidget.build(app).apply(app, view))
        val exactly = View.MeasureSpec.EXACTLY
        view.measure(
            View.MeasureSpec.makeMeasureSpec(800, exactly),
            View.MeasureSpec.makeMeasureSpec(1200, exactly),
        )
        view.layout(0, 0, 800, 1200)
        return view
    }

    private fun rows(): List<ViewGroup> = widget().findViewById<ListView>(R.id.widget_list)
        .let { list -> (0 until list.childCount).map { list.getChildAt(it) as ViewGroup } }

    private fun texts() =
        rows().map { it.findViewById<TextView>(R.id.row_text).text.toString() }

    private fun tap(id: Int, row: View = widget()) {
        assertTrue(row.findViewById<View>(id).performClick())
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** Looks at what was sent to the home screen, so it also checks that an update was sent. */
    private fun panelShown() = shadowOf(AppWidgetManager.getInstance(app)).getViewFor(widgetId)
        .findViewById<View>(R.id.widget_panel).visibility == View.VISIBLE

    @Test
    fun lists_todays_todos() {
        store.addNote("Trash")
        store.addNote("Later", scheduled = today.plusDays(1))
        store.addNote("Overdue", scheduled = today.minusDays(1))
        assertEquals(listOf("Overdue", "Trash"), texts())
    }

    @Test
    fun new_note_button_opens_the_capture_screen_directly() {
        tap(R.id.widget_add)
        assertEquals(
            CaptureActivity::class.java.name,
            shadowOf(app).nextStartedActivity.component?.className,
        )
    }

    @Test
    fun done_completes_without_opening_the_app() {
        val id = store.addNote("Trash")
        store.addNote("Other")
        tap(R.id.row_done, rows().last())
        assertTrue(store.note(id)!!.done)
        assertEquals(listOf("Other"), texts())
        assertNull(shadowOf(app).nextStartedActivity)
    }

    @Test
    fun tomorrow_counts_from_today_also_for_an_overdue_todo() {
        val id = store.addNote("Trash", scheduled = today.minusDays(5))
        tap(R.id.row_reschedule, rows().single())
        assertTrue(panelShown())
        tap(R.id.panel_tomorrow)
        assertEquals(today.plusDays(1), store.note(id)?.scheduled)
        assertTrue(texts().isEmpty())
        assertFalse(panelShown())
        assertNull(shadowOf(app).nextStartedActivity)
    }

    @Test
    fun next_week_is_seven_days_from_today() {
        val id = store.addNote("Trash")
        tap(R.id.row_reschedule, rows().single())
        tap(R.id.panel_next_week)
        assertEquals(today.plusDays(7), store.note(id)?.scheduled)
    }

    @Test
    fun any_other_date_can_be_picked() {
        val id = store.addNote("Trash")
        tap(R.id.row_reschedule, rows().single())
        tap(R.id.panel_pick)
        val intent = shadowOf(app).nextStartedActivity
        assertEquals(PickDateActivity::class.java.name, intent.component?.className)

        Robolectric.buildActivity(PickDateActivity::class.java, intent).setup()
        val dialog = ShadowDialog.getLatestDialog() as DatePickerDialog
        val date = today.plusDays(40)
        dialog.updateDate(date.year, date.monthValue - 1, date.dayOfMonth)
        dialog.getButton(DatePickerDialog.BUTTON_POSITIVE).performClick()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(date, store.note(id)?.scheduled)
        assertFalse(panelShown())
    }

    @Test
    fun cancel_hides_the_dates_and_changes_nothing() {
        val id = store.addNote("Trash")
        tap(R.id.row_body, rows().single())
        tap(R.id.panel_cancel)
        assertFalse(panelShown())
        assertEquals(today, store.note(id)?.scheduled)
    }

    @Test
    fun open_shows_the_note_in_the_app() {
        val id = store.addNote("Trash")
        tap(R.id.row_body, rows().single())
        tap(R.id.panel_open)
        val intent = shadowOf(app).nextStartedActivity
        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertEquals(id, intent.noteId)
    }
}
