package com.squirtles.core.mediaservice

import android.os.Bundle
import androidx.media3.session.SessionCommand

private const val ACTION_SEEK_FORWARD = "action_seek_forward"
private const val ACTION_SEEK_REWIND = "action_seek_rewind"
private const val ACTION_PLAY_AND_PAUSE = "action_play_and_pause"
const val SEEK_TO_DURATION = 5_000L

sealed interface PlayerCommand {
    val customAction: String
    val displayName: String
    val sessionCommand: SessionCommand

    // 기존 람다 프로퍼티 ((Boolean) -> Int)를 함수로 변경하여 가독성 향상
    fun getIconResId(isPlaying: Boolean): Int

    data object SeekRewind : PlayerCommand {
        override val customAction: String = ACTION_SEEK_REWIND
        override val displayName: String = "SeekRewind"
        override val sessionCommand: SessionCommand =
            SessionCommand(ACTION_SEEK_REWIND, Bundle.EMPTY)

        override fun getIconResId(isPlaying: Boolean): Int =
            androidx.media3.session.R.drawable.media3_icon_skip_back_5
    }

    data object PlayAndPause : PlayerCommand {
        override val customAction: String = ACTION_PLAY_AND_PAUSE
        override val displayName: String = "PlayPause"
        override val sessionCommand: SessionCommand =
            SessionCommand(ACTION_PLAY_AND_PAUSE, Bundle.EMPTY)

        override fun getIconResId(isPlaying: Boolean): Int {
            return if (isPlaying) {
                androidx.media3.session.R.drawable.media3_icon_pause
            } else {
                androidx.media3.session.R.drawable.media3_icon_play
            }
        }
    }

    data object SeekForward : PlayerCommand {
        override val customAction: String = ACTION_SEEK_FORWARD
        override val displayName: String = "SeekForward"
        override val sessionCommand: SessionCommand =
            SessionCommand(ACTION_SEEK_FORWARD, Bundle.EMPTY)

        override fun getIconResId(isPlaying: Boolean): Int =
            androidx.media3.session.R.drawable.media3_icon_skip_forward_5
    }

    companion object {
        val allPlayerCommands = listOf(
            PlayerCommand.SeekRewind,
            PlayerCommand.PlayAndPause,
            PlayerCommand.SeekForward
        )
    }
}
