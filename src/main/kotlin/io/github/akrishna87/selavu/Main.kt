package io.github.akrishna87.selavu

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.akrishna87.selavu.core.TxType
import io.github.akrishna87.selavu.ui.SelavuApp
import io.github.akrishna87.selavu.ui.SelavuTheme

fun main() = application {
    val vm = remember { AppViewModel() }
    Window(
        onCloseRequest = ::exitApplication,
        title = "Selavu",
        icon = remember { BitmapPainter(AppIcon.image.toComposeImageBitmap()) },
        state = rememberWindowState(size = DpSize(1000.dp, 760.dp)),
        onPreviewKeyEvent = { e ->
            // Esc goes back; Ctrl+E / Ctrl+I start an expense / an income.
            if (e.type != KeyEventType.KeyDown) false
            else when {
                e.key == Key.Escape -> vm.back()
                e.isCtrlPressed && e.key == Key.E -> { vm.open(Screen.Edit(TxType.EXPENSE)); true }
                e.isCtrlPressed && e.key == Key.I -> { vm.open(Screen.Edit(TxType.INCOME)); true }
                else -> false
            }
        },
    ) {
        window.minimumSize = java.awt.Dimension(720, 560)
        SelavuTheme { SelavuApp(vm) }
    }
}
