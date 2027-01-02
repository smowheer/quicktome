package io.github.smowheer.quicktome

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import java.time.LocalDate

/**
 * Takes a new note. Uses plain views instead of Compose, because it has to open as
 * fast as possible also when the app is not running.
 */
class CaptureActivity : Activity() {
    private val store by lazy { NoteStore.get(this) }
    private val draft by lazy { getSharedPreferences("draft", MODE_PRIVATE) }

    private lateinit var input: EditText
    private var notebookId = NoteStore.INBOX
    private var scheduled: LocalDate? = LocalDate.now()
    private var saved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_capture)
        keepAboveKeyboard()

        savedInstanceState?.let {
            notebookId = it.getLong("notebook")
            scheduled = it.getString("scheduled")?.let(LocalDate::parse)
        }

        input = findViewById(R.id.capture_text)
        input.setText(draft.getString("text", ""))
        input.setSelection(input.length())
        input.requestFocus()

        findViewById<View>(R.id.capture_root).setOnClickListener { finish() }
        findViewById<View>(R.id.capture_save).setOnClickListener { save() }
        findViewById<View>(R.id.capture_date).setOnClickListener(::chooseDate)
        findViewById<View>(R.id.capture_notebook).setOnClickListener(::chooseNotebook)
        showChoices()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("notebook", notebookId)
        outState.putString("scheduled", scheduled?.toString())
    }

    /** Leaving without saving keeps the text for the next time, so no thought is lost. */
    override fun onPause() {
        super.onPause()
        draft.edit().putString("text", if (saved) "" else input.text.toString()).commit()
    }

    private fun save() {
        if (input.text.isNotBlank()) {
            store.addNote(input.text.toString(), notebookId, scheduled)
        }
        saved = true
        finish()
    }

    private fun showChoices() {
        findViewById<TextView>(R.id.capture_date).text = scheduled.label()
        findViewById<TextView>(R.id.capture_notebook).text =
            store.notebooks().first { it.id == notebookId }.name
    }

    private fun chooseDate(anchor: View) {
        fun set(date: LocalDate?) {
            scheduled = date
            showChoices()
        }
        menu(
            anchor,
            listOf(
                "Today" to { set(LocalDate.now()) },
                "Tomorrow" to { set(tomorrow()) },
                "Next week" to { set(nextWeek()) },
                "Pick date" to { showDatePicker(this, scheduled) { set(it) } },
                "No date" to { set(null) },
            ),
        )
    }

    private fun chooseNotebook(anchor: View) = menu(
        anchor,
        store.notebooks().map { notebook ->
            notebook.name to {
                notebookId = notebook.id
                showChoices()
            }
        },
    )

    private fun menu(anchor: View, choices: List<Pair<String, () -> Unit>>) {
        PopupMenu(this, anchor).apply {
            choices.forEachIndexed { index, (title, choose) ->
                menu.add(0, index, index, title).setOnMenuItemClickListener {
                    choose()
                    true
                }
            }
            show()
        }
    }

    private fun keepAboveKeyboard() {
        window.setDecorFitsSystemWindows(false)
        findViewById<View>(R.id.capture_root).setOnApplyWindowInsetsListener { view, insets ->
            val bars = insets.getInsets(
                WindowInsets.Type.systemBars() or
                    WindowInsets.Type.displayCutout() or
                    WindowInsets.Type.ime()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsets.CONSUMED
        }
    }
}
