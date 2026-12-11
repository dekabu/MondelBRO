package ru.smak.fractal05_405_2026.domain

data class Plane(
    var xMin: Double,
    var xMax: Double,
    var yMin: Double,
    var yMax: Double,
    var width: Int = 0,
    var height: Int = 0
){
    val xDen : Double
        get() = width / (xMax-xMin)
    val yDen : Double
        get() = height / (yMax-yMin)
    fun fitToSize(newWidth: Int, newHeight: Int): Plane {
        val dx = xMax - xMin
        val dy = yMax - yMin

        val scale = maxOf(
            dx / newWidth,
            dy / newHeight
        )

        val extraX = maxOf(0.0, scale * newWidth - dx) / 2
        val extraY = maxOf(0.0, scale * newHeight - dy) / 2

        return copy(
            xMin = xMin - extraX,
            xMax = xMax + extraX,
            yMin = yMin - extraY,
            yMax = yMax + extraY,
            width = newWidth,
            height = newHeight
        )
    }
}