package ru.smak.fractal05_405_2026.application

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.writeString
import ru.smak.fractal05_405_2026.domain.Plane
import io.github.vinceglb.filekit.readString
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.dialogs.FileKitType

object FractalFileManager {

    //TODO: сохранение в png и jpg

    suspend fun save(plane: Plane): Boolean {
        return try {
            val file = FileKit.openFileSaver(
                suggestedName = "my_fractal",
                defaultExtension = "frac",
                allowedExtensions = setOf("frac")
            ) ?: return false
            val text = "${plane.xMin},${plane.xMax},${plane.yMin},${plane.yMax}"
            file.writeString(text)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun load(): Plane? {
        return try {
            val file = FileKit.openFilePicker(type = FileKitType.File("frac")) ?: return null
            val parts = file.readString().split(",")

            if (parts.size == 4) {
                Plane(
                    xMin = parts[0].toDouble(),
                    xMax = parts[1].toDouble(),
                    yMin = parts[2].toDouble(),
                    yMax = parts[3].toDouble()
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }
}