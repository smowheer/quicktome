package io.github.smowheer.quicktome

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import java.time.LocalDate
import java.util.Calendar

/** Shows only a date picker over the home screen, for rescheduling from the widget. */
class PickDateActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = NoteStore.get(this)
        val note = intent.noteId?.let(store::note)
        if (note == null) {
            finish()
            return
        }
        showDatePicker(this, note.scheduled) {
            TodayWidget.select(this, null)
            store.schedule(note.id, it)
        }.setOnDismissListener { finish() }
    }

    companion object {
        fun intent(context: Context, noteId: Long): Intent =
            Intent(context, PickDateActivity::class.java)
                .setData(noteUri(noteId))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    }
}

/** Opens on [current], or on today when that is in the past. */
fun showDatePicker(
    context: Context,
    current: LocalDate?,
    onPicked: (LocalDate) -> Unit,
): DatePickerDialog {
    val start = maxOf(current ?: LocalDate.now(), LocalDate.now())
    return DatePickerDialog(
        context,
        { _, year, month, day -> onPicked(LocalDate.of(year, month + 1, day)) },
        start.year,
        start.monthValue - 1,
        start.dayOfMonth,
    ).apply {
        datePicker.firstDayOfWeek = Calendar.MONDAY
        show()
    }
}

/** A note's address. Makes intents for different notes different from each other. */
fun noteUri(id: Long): Uri = Uri.parse("quicktome:note/$id")

val Intent.noteId: Long?
    get() = data?.schemeSpecificPart?.substringAfter("note/")?.toLongOrNull()
