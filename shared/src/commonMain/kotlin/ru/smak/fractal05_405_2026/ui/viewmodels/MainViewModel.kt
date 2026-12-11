package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.application.Converter
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.ui.rendering.Rect
import kotlin.collections.copy

class MainViewModel: ViewModel() {
    private var basePlane = Plane(
        -2.0,
        1.0,
        -1.0,
        1.0
    )
    var plane: Plane by mutableStateOf(basePlane.copy())
    var showSelection by mutableStateOf(false)

    var selectionRect by mutableStateOf(Rect())

    fun onCanvasSizeChange(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return

        plane = basePlane.fitToSize(
            size.width,
            size.height
        )
    }

    fun addSelectionPoint(point: Offset) {
        selectionRect = selectionRect.addPoint(point)
    }

    fun clearSelection() {
        if (selectionRect.isDefined &&
            plane.width > 0 && plane.height > 0) {
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)

            if (xMin < xMax && yMin < yMax) {
                basePlane = plane.copy(xMin, xMax, yMin, yMax)

                plane = basePlane.fitToSize(
                    plane.width,
                    plane.height
                )
            }
        }

        selectionRect = selectionRect.clear()
    }
}