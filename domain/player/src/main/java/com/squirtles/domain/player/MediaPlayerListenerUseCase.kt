package com.squirtles.domain.player

import androidx.media3.common.Player
import androidx.media3.common.Tracks
import com.squirtles.core.mediaservice.MediaControllerProvider
import com.squirtles.core.model.PlayerState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/* 현재 플레이어에 이벤트 리스너 등록 -> 로딩,재생,seekbar 탐색, 재생시간 등 데이터를 UI데이터로 변환  */
class MediaPlayerListenerUseCase @Inject constructor(
    private val mediaControllerProvider: MediaControllerProvider
) {
    fun playerStateFlow() = callbackFlow {
        val mediaController = mediaControllerProvider.mediaControllerFlow.first()

        fun sendCurrentState() {
            val newState = if (mediaController.currentMediaItem!=null) {
                PlayerState(
                    id = mediaController.currentMediaItem!!.mediaId,
                    isLoading = mediaController.isLoading,
                    isPlaying = mediaController.isPlaying,
                    hasNext = mediaController.hasNextMediaItem(),
                    currentPosition = mediaController.currentPosition,
                    duration = mediaController.duration,
                    bufferPercentage = mediaController.bufferedPercentage
                )
            } else {
                PlayerState()
            }
            trySend(newState) // UI로 배달!
        }

        // 2. 감시자(Listener) 설정
        val playerListener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                sendCurrentState()
            }

            override fun onIsLoadingChanged(isLoading: Boolean) {
                sendCurrentState()
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                // 사용자가 탐색바를 움직였을 때 (SEEK)
                if (reason==Player.DISCONTINUITY_REASON_SEEK) {
                    sendCurrentState()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState==Player.STATE_ENDED) {
                    mediaController.seekTo(0)
                    mediaController.pause()
                }
                sendCurrentState()
            }

            override fun onTracksChanged(tracks: Tracks) {
                sendCurrentState()
            }
        }

        // 리스너 등록 및 초기 상태 발송
        mediaController.addListener(playerListener)
        sendCurrentState()

        // 타이머 (재생 중일 때만 1초마다 위치 갱신)
        val timerJob = launch {
            while (isActive) { // Flow가 살아있는 동안 계속 반복
                if (mediaController.isPlaying) {
                    sendCurrentState()
                }
                delay(1000L)
            }
        }

        // 종료 처리 (awaitClose)
        awaitClose {
            mediaController.removeListener(playerListener)
        }
    }
}
