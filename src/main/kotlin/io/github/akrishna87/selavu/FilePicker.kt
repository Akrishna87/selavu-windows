package io.github.akrishna87.selavu

import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.JFileChooser
import javax.swing.UIManager

/** Windows file dialogs (blocking: they return when the person has chosen or cancelled). */
object FilePicker {
    init {
        runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
    }

    fun saveFile(suggestedName: String): File? {
        val d = FileDialog(null as Frame?, "Export to Excel", FileDialog.SAVE)
        d.file = suggestedName
        d.isVisible = true
        val name = d.file ?: return null
        return File(d.directory, name)
    }

    fun openFiles(): List<File> {
        val d = FileDialog(null as Frame?, "Import Excel or CSV", FileDialog.LOAD)
        d.isMultipleMode = true
        d.setFilenameFilter { _, n -> n.lowercase().let { it.endsWith(".xlsx") || it.endsWith(".csv") || it.endsWith(".txt") } }
        d.isVisible = true
        return d.files.toList()
    }

    fun pickFolder(): File? {
        val c = JFileChooser().apply {
            dialogTitle = "Choose a folder to export into"
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        }
        return if (c.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) c.selectedFile else null
    }
}
