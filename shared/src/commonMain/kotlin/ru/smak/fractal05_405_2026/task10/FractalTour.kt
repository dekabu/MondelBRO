package ru.smak.fractal05_405_2026.task10

import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import java.awt.image.BufferedImage
import java.io.File

/** Desktop export. Call on a worker thread; UI owns the file dialog. */
object FractalTour {
    private fun Plane.viewport() = Viewport(xMin, xMax, yMin, yMax)

    fun export(
        keyframes: List<Plane>,
        renderer: FractalRenderer,
        output: File,
        durationSeconds: Double,
        fps: Int = 30,
        width: Int = 640,
        height: Int = 360,
        ffmpeg: String = "ffmpeg",
        onProgress: (Int, Int) -> Unit = { _, _ -> },
        isCancelled: () -> Boolean = { false },
    ) {
        // Copy mutable Plane coordinates before generating frames.
        val keys = keyframes.map { it.viewport() }
        VideoExporter.export(
            keys = keys, durationSeconds = durationSeconds, fps = fps,
            width = width, height = height, output = output, ffmpeg = ffmpeg,
            renderer = FrameRenderer { view, w, h ->
                val plane = Plane(view.xMin, view.xMax, view.yMin, view.yMax, w, h)
                val pixels = renderer.render(plane)
                BufferedImage(w, h, BufferedImage.TYPE_INT_RGB).apply {
                    setRGB(0, 0, w, h, pixels, 0, w)
                }
            },
            onProgress = onProgress, isCancelled = isCancelled,
        )
    }
}
