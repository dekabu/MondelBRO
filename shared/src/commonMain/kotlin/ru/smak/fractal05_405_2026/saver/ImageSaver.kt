package ru.smak.fractal05_405_2026.saver

import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Plane
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter

object ImageSaver {

    fun saveFractal(plane: Plane, renderer: FractalRenderer) {
        if (plane.width <= 0 || plane.height <= 0) return

        // Диалог сохранения
        val fileChooser = JFileChooser().apply {
            dialogTitle = "Сохранить"
            isAcceptAllFileFilterUsed = false

            val pngFilter = FileNameExtensionFilter("PNG (*.png)", "png")
            val jpgFilter = FileNameExtensionFilter("JPEG (*.jpg, *.jpeg)", "jpg", "jpeg")

            addChoosableFileFilter(pngFilter)
            addChoosableFileFilter(jpgFilter)
            fileFilter = pngFilter
        }

        if (fileChooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) {
            return
        }

        var file = fileChooser.selectedFile ?: return

        // Проверка (и исправление) расширения
        val selectedFilter = fileChooser.fileFilter as? FileNameExtensionFilter
        val isJpg = selectedFilter?.extensions?.contains("jpg") == true
        val targetExtension = if (isJpg) "jpg" else "png"

        val currentName = file.name
        val hasCorrectExtension = if (isJpg) {
            currentName.endsWith(".jpg", ignoreCase = true) || currentName.endsWith(".jpeg", ignoreCase = true)
        } else {
            currentName.endsWith(".png", ignoreCase = true)
        }

        if (!hasCorrectExtension) {
            val nameWithoutExt = if (currentName.contains(".")) {
                currentName.substringBeforeLast(".")
            } else {
                currentName
            }
            file = File(file.parentFile, "$nameWithoutExt.$targetExtension")
        }

        // Получение изображения
        val pixels = renderer.render(plane)
        val bufferedImage = BufferedImage(plane.width, plane.height, BufferedImage.TYPE_INT_RGB)
        bufferedImage.setRGB(0, 0, plane.width, plane.height, pixels, 0, plane.width)

        drawCoordinates(bufferedImage, plane)

        // Сохранение
        try {
            ImageIO.write(bufferedImage, targetExtension, file)
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(null, "Ошибка при сохранении: ${e.message}", "Ошибка", JOptionPane.ERROR_MESSAGE)
        }
    }

    private fun drawCoordinates(image: BufferedImage, plane: Plane) {
        val g2d = image.createGraphics()
        try {
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)

            val text = "x: [${plane.xMin}; ${plane.xMax}], y: [${plane.yMin}; ${plane.yMax}]"
            g2d.font = Font("SansSerif", Font.PLAIN, 12)

            val metrics = g2d.fontMetrics
            val padding = 4
            val x = 10
            val y = image.height - 10

            g2d.color = Color(0, 0, 0, 160)
            g2d.fillRect(x - padding, y - metrics.ascent - padding, metrics.stringWidth(text) + padding * 2, metrics.height + padding)

            g2d.color = Color.WHITE
            g2d.drawString(text, x, y)
        } finally {
            g2d.dispose()
        }
    }
}