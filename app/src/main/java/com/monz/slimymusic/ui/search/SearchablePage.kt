package com.monz.slimymusic.ui.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp

/** Page content with a search box above it, opened by [SearchState.show] or by pulling down. */
@Composable
fun SearchablePage(
    search: SearchState,
    placeholder: String,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    val pullToSearch = rememberPullToSearchConnection(search)
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(search.focusRequests) {
        if (search.focusRequests > 0 && search.isVisible) {
            focusRequester.requestFocus()
        }
    }

    Column(modifier = modifier.nestedScroll(pullToSearch)) {
        AnimatedVisibility(visible = search.isVisible) {
            OutlinedTextField(
                value = search.query,
                onValueChange = { search.query = it },
                placeholder = { Text(placeholder) },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(onClick = search::clear) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .focusRequester(focusRequester),
            )
        }
        content(Modifier.weight(1f).fillMaxWidth())
    }
}
