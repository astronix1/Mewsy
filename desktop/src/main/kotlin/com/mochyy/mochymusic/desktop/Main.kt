// Mewsy desktop is built on Mochy Music by realidkroo: https://github.com/realidkroo/mochy-music
package com.mochyy.mochymusic.desktop

import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.mochyy.mochymusic.shared.ui.MewsyMark
import androidx.compose.runtime.LaunchedEffect
import java.awt.Taskbar
import javax.imageio.ImageIO
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.mochyy.mochymusic.shared.data.CachedMusicRepository
import com.mochyy.mochymusic.shared.data.DesktopMusicRepository
import com.mochyy.mochymusic.shared.player.DesktopAudioPlayer
import com.mochyy.mochymusic.shared.theme.MochySharedTheme
import com.mochyy.mochymusic.shared.ui.MochyApp

fun main(args: Array<String>) = application {
    val repository = remember { CachedMusicRepository(DesktopMusicRepository()) }
    val player = remember { DesktopAudioPlayer() }

    LaunchedEffect(Unit) {
        // Set the Dock icon for development launches as well as the packaged app icon.
        runCatching {
            if (Taskbar.isTaskbarSupported()) {
                val taskbar = Taskbar.getTaskbar()
                if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    Thread.currentThread().contextClassLoader.getResourceAsStream("mewsy-icon.png")?.use {
                        taskbar.iconImage = ImageIO.read(it)
                    }
                }
            }
        }
    }

    Window(
        onCloseRequest = {
            player.release()
            exitApplication()
        },
        title = "Mewsy",
        icon = rememberVectorPainter(MewsyMark),
        state = rememberWindowState(width = 1280.dp, height = 840.dp),
    ) {
        window.minimumSize = java.awt.Dimension(960, 680)
        MochySharedTheme {
            MochyApp(
                repository = repository,
                player = player,
                startOnSearch = "--search" in args,
            )
        }
    }
}
