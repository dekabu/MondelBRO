package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.application.Converter
import ru.smak.fractal05_405_2026.application.Task6CancelAction
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.Complex
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.ui.rendering.Rect
import kotlin.collections.copy
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.smak.fractal05_405_2026.application.FractalFileManager

class MainViewModel: ViewModel() {
    private var base: Plane by mutableStateOf(Plane(
        -2.0,
        1.0,
        -1.0,
        1.0
    ))

    var plane: Plane by mutableStateOf(base)

    var showSelection by mutableStateOf(false)

    var selectionRect by mutableStateOf(Rect())

    var juliaPoint: Complex? by mutableStateOf(null)

    fun onCanvasSizeChange(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        plane = base.expandToRatio(size.width.toDouble() / size.height)
            .copy(width = size.width, height = size.height)
    }

    fun addSelectionPoint(point: Offset) {
        selectionRect = selectionRect.addPoint(point)
    }

    fun clearSelection() {
        if (selectionRect.isDefined) {
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)

            base = base.copy(xMin, xMax, yMin, yMax)
            plane = base.expandToRatio(plane.width.toDouble() / plane.height)
                .copy(width = plane.width, height = plane.height)
            cancelAction.save(plane)

        }

        selectionRect = selectionRect.clear()
    }

    private val cancelAction = Task6CancelAction()

    fun undo() {
        val previous = cancelAction.undo() ?: return   // если пусто, то ничего не делаем
        plane = previous.copy(
            width = plane.width,
            height = plane.height
        ) // на основе копии previous создаётся новое окно с новыми размерами окна
    }
    fun selectJuliaPoint(pos: Offset) {
        juliaPoint = Complex(
            Converter.xScrToCrt(pos.x, plane),
            Converter.yScrToCrt(pos.y, plane)
        )
    }

    fun saveToFile() {
        viewModelScope.launch {
            FractalFileManager.save(plane)
        }
    }

    fun loadFromFile() {
        viewModelScope.launch {
            val loadedPlane = FractalFileManager.load()
            if (loadedPlane != null) {
                plane = loadedPlane.copy(
                    width = plane.width,
                    height = plane.height
                )
            }
        }
    }
}