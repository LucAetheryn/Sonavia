package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.repository.SongRepository
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Songs the poster editor offers: the ones the user liked first, then the rest of the library. */
class PosterViewModel(
    songRepository: SongRepository,
) : BaseViewModel() {
    val songs: StateFlow<List<SongEntity>> =
        combine(songRepository.getLikedSongs(), songRepository.getAllSongs(200)) { liked, all ->
            (liked + all).distinctBy { it.videoId }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
