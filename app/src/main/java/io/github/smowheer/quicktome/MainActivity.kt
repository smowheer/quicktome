package io.github.smowheer.quicktome

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private val store by lazy { NoteStore.get(this) }

    /** Goes up when the notes or the day may have changed, so that the lists are read again. */
    private var revision by mutableIntStateOf(0)
    private var openNote by mutableStateOf<Long?>(null)
    private val onChange = { revision++; Unit }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        openNote = if (savedInstanceState == null) {
            intent.noteId
        } else {
            savedInstanceState.getLong("note").takeIf { it != 0L }
        }
        store.addListener(onChange)
        setContent {
            val colors =
                if (isSystemInDarkTheme()) dynamicDarkColorScheme(this)
                else dynamicLightColorScheme(this)
            MaterialTheme(colors) {
                App(store, revision, openNote, onOpen = { openNote = it })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.noteId?.let { openNote = it }
    }

    override fun onResume() {
        super.onResume()
        revision++
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("note", openNote ?: 0)
    }

    override fun onDestroy() {
        store.removeListener(onChange)
        super.onDestroy()
    }

    companion object {
        fun intent(context: Context, noteId: Long): Intent =
            Intent(context, MainActivity::class.java).setData(noteUri(noteId))
    }
}
