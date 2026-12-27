package com.monz.slimymusic.ui.library

import android.Manifest.permission.READ_MEDIA_AUDIO
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.monz.slimymusic.data.Album
import com.monz.slimymusic.data.Artist
import com.monz.slimymusic.data.Song
import com.monz.slimymusic.data.SongRepository
import com.monz.slimymusic.data.groupIntoAlbums
import com.monz.slimymusic.data.groupIntoArtists
import com.monz.slimymusic.ui.search.SearchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val hasPermission: Boolean,
    /** Null until the first scan finishes. */
    val songs: List<Song>? = null,
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
) {
    val allSongs: List<Song> get() = songs.orEmpty()
}

/** The scanned library, plus what's open and searched on the library tabs. Survives rotation. */
class LibraryViewModel(
    private val repository: SongRepository,
    initiallyHasPermission: Boolean,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(LibraryUiState(initiallyHasPermission))
    val uiState: StateFlow<LibraryUiState> = mutableUiState.asStateFlow()

    /** The search box on the Songs tab. */
    val songsSearch = SearchState()
    val albumsState = AlbumsState()
    val artistsState = ArtistsState()

    private var scanJob: Job? = null

    init {
        if (initiallyHasPermission) rescan()
    }

    fun onPermissionChanged(hasPermission: Boolean) {
        mutableUiState.update { it.copy(hasPermission = hasPermission) }
        if (hasPermission && scanJob == null) rescan()
    }

    fun rescan() {
        if (!uiState.value.hasPermission) return
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            val songs = repository.loadSongs()
            mutableUiState.update {
                it.copy(
                    songs = songs,
                    albums = groupIntoAlbums(songs),
                    artists = groupIntoArtists(songs),
                )
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                LibraryViewModel(
                    repository = SongRepository(app.contentResolver),
                    initiallyHasPermission =
                        app.checkSelfPermission(READ_MEDIA_AUDIO) == PERMISSION_GRANTED,
                )
            }
        }
    }
}
