package com.squirtles.core.mediaservice

import android.os.Build
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

@OptIn(UnstableApi::class)
internal class CustomMediaSessionCallback : MediaSession.Callback {

    /* MediaSession이 MediaController의 연결 요청을 수락할 때 사용할 수 있는 명령어 집합을 구성하고 반환 */
    override fun onConnect(
        session: MediaSession,
        controller: MediaSession.ControllerInfo
    ): MediaSession.ConnectionResult =

        if (session.isMediaNotificationController(controller)) {
            val connectionResult = super.onConnect(session, controller)
            val availableSessionCommands = connectionResult.availableSessionCommands.buildUpon()

            // 2. 리스트 복사 및 안드로이드 버전별 정렬 처리
            var customCommands = PlayerCommand.allPlayerCommands

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                // 안드로이드 14 (API 34) 이상에서는 순서 반전
                customCommands = customCommands.reversed()
            }

            customCommands.forEach { command ->
                availableSessionCommands.add(command.sessionCommand)
            }

            MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(availableSessionCommands.build())
                .setCustomLayout(
                    customCommands
                        .filter {
                            it.customAction==PlayerCommand.SeekRewind.customAction
                                    || it.customAction==PlayerCommand.SeekForward.customAction
                        }.map { command ->
                            CommandButton.Builder()
                                .setDisplayName(command.displayName)
                                .setIconResId(command.getIconResId(session.player.isPlaying))
                                .setSessionCommand(command.sessionCommand)
                                .build()
                        }
                )
                .build()
        } else {
            MediaSession.ConnectionResult.AcceptedResultBuilder(session).build()
        }

    override fun onCustomCommand(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        customCommand: SessionCommand,
        args: Bundle
    ): ListenableFuture<SessionResult> {

        when (customCommand.customAction) {
            PlayerCommand.SeekRewind.customAction -> {
                session.player.run {
                    seekTo(currentPosition - SEEK_TO_DURATION)
                }
            }

            PlayerCommand.PlayAndPause.customAction -> {
                if (!session.player.isPlaying) session.player.play()
                else session.player.pause()
            }

            PlayerCommand.SeekForward.customAction -> {
                session.player.run {
                    seekTo(currentPosition + SEEK_TO_DURATION)
                }
            }
        }

        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
    }
}
