package com.monz.slimymusic.ui.search

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The text and visibility of one search box. */
@Stable
class SearchState {
    var query by mutableStateOf("")
    private var manuallyShown by mutableStateOf(false)

    /** Increases each time a hidden box is shown, telling it to take keyboard focus. */
    var focusRequests by mutableIntStateOf(0)
        private set

    val isVisible: Boolean
        get() = manuallyShown || query.isNotEmpty()

    fun show() {
        val wasHidden = !isVisible
        manuallyShown = true
        if (wasHidden) {
            focusRequests++
        }
    }

    fun clear() {
        query = ""
        manuallyShown = false
    }
}
