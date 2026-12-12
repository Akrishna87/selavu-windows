package io.github.akrishna87.selavu.data

import io.github.akrishna87.selavu.core.Ledger
import io.github.akrishna87.selavu.core.Money
import io.github.akrishna87.selavu.core.billsDueWithin
import io.github.akrishna87.selavu.core.shortDate
import java.awt.SystemTray
import java.awt.Toolkit
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.time.LocalDate

/**
 * Notifies about credit card bills with something still to pay that are due within three days
 * or overdue, as a Windows notification from the tray. Runs from the saved ledger; nothing goes online.
 * Each bill is shown once a day.
 */
object BillReminders {
    const val DAYS_BEFORE = 3L
    private val shown = mutableMapOf<String, LocalDate>()
    private var tray: TrayIcon? = null

    fun check(ledger: Ledger, today: LocalDate = LocalDate.now()) {
        if (!ledger.settings.billReminders) return
        for ((account, bill) in ledger.billsDueWithin(DAYS_BEFORE, today)) {
            if (shown[account.id] == today) continue
            val days = bill.daysLeft(today)
            val amount = Money.format(bill.remaining, account.currency)
            val text = when {
                days < 0 -> "$amount was due on ${shortDate(bill.dueDate, today)}."
                days == 0L -> "$amount is due today."
                days == 1L -> "$amount is due tomorrow."
                else -> "$amount is due on ${shortDate(bill.dueDate, today)}."
            }
            if (notify("${account.name} bill", text)) shown[account.id] = today
        }
    }

    private fun notify(title: String, text: String): Boolean {
        if (!SystemTray.isSupported()) return false
        val icon = tray ?: runCatching {
            val image = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB).also { img ->
                val g = img.createGraphics()
                g.color = java.awt.Color(0x0A, 0x84, 0xFF)
                g.fillOval(0, 0, 15, 15)
                g.dispose()
            }
            TrayIcon(image, "Selavu").also { it.isImageAutoSize = true; SystemTray.getSystemTray().add(it) }
        }.getOrNull()?.also { tray = it } ?: return false
        icon.displayMessage(title, text, TrayIcon.MessageType.INFO)
        return true
    }
}
