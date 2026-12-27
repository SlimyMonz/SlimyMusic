package com.monz.slimymusic.ui.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

private val PULL_THRESHOLD = 24.dp

/** Shows the search box when the user keeps dragging down past the top of a list. */
@Composable
fun rememberPullToSearchConnection(search: SearchState): NestedScrollConnection {
    val thresholdPx = with(LocalDensity.current) { PULL_THRESHOLD.toPx() }
    return remember(search, thresholdPx) {
        var pulledDistance = 0f
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y > 0f) {
                        pulledDistance += available.y
                        if (pulledDistance >= thresholdPx) {
                            search.show()
                            pulledDistance = 0f
                        }
                    } else if (consumed.y < 0f || available.y < 0f) {
                        pulledDistance = 0f
                    }
                }
                return super.onPostScroll(consumed, available, source)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                pulledDistance = 0f
                return Velocity.Zero
            }
        }
    }
}
