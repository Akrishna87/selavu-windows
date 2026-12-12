package io.github.akrishna87.selavu

import java.awt.image.BufferedImage
import javax.imageio.ImageIO

/** The app icon (src/main/resources/icon.png), for the window, taskbar and tray. */
object AppIcon {
    val image: BufferedImage by lazy {
        AppIcon::class.java.getResourceAsStream("/icon.png")!!.use { ImageIO.read(it) }
    }
}
