package ru.smak.fractal05_405_2026

import androidx.compose.runtime.*
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Julia
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.saver.ImageSaver
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import ru.smak.fractal05_405_2026.domain.ColorScheme
import ru.smak.fractal05_405_2026.domain.ColorSchemes

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Fractal05-405-2026",
    ) {
        val nMax = 200
        val rSquared = 4.0

        var power by remember { mutableStateOf(2) }

        var colorScheme by remember {
            mutableStateOf<ColorScheme>(ColorSchemes.Original)
        }

        val fractal: AlgebraicFractal = remember(power) {
            Mandelbrot(nMax, rSquared, power)
        }

        val renderer = remember(fractal, colorScheme) {
            FractalRenderer(fractal, colorScheme)
        }

        val painter = remember(renderer) {
            ComposableFractalPainter(renderer)
        }

        val viewModel = remember { MainViewModel() }

        MenuBar {
            Menu("Формула") {
                RadioButtonItem(
                    text = "z² + c",
                    selected = power == 2,
                    onClick = { power = 2 }
                )

                RadioButtonItem(
                    text = "z³ + c",
                    selected = power == 3,
                    onClick = { power = 3 }
                )

                RadioButtonItem(
                    text = "z⁵ + c",
                    selected = power == 5,
                    onClick = { power = 5 }
                )
            }

            Menu("Цветовая схема") {
                RadioButtonItem(
                    text = "Исходная",
                    selected = colorScheme == ColorSchemes.Original,
                    onClick = {
                        colorScheme = ColorSchemes.Original
                    }
                )

                RadioButtonItem(
                    text = "Океан",
                    selected = colorScheme == ColorSchemes.Ocean,
                    onClick = {
                        colorScheme = ColorSchemes.Ocean
                    }
                )

                RadioButtonItem(
                    text = "Огонь",
                    selected = colorScheme == ColorSchemes.Fire,
                    onClick = {
                        colorScheme = ColorSchemes.Fire
                    }
                )

                RadioButtonItem(
                    text = "Северное сияние",
                    selected = colorScheme == ColorSchemes.Aurora,
                    onClick = {
                        colorScheme = ColorSchemes.Aurora
                    }
                )
            }
            Menu("Файл") {
                Item("Сохранить", onClick = viewModel::saveToFile)
                Item("Открыть", onClick = viewModel::loadFromFile)
                Item("Создать изображение", onClick = {
                    ImageSaver.saveFractal(viewModel.plane, renderer)
                })
            }
        }

        App(viewModel, painter)

        val jp = viewModel.juliaPoint
        if (jp != null) {
            val juliaFractal: AlgebraicFractal = remember(jp) { Julia(jp, nMax, rSquared) }
            val juliaRenderer = remember(juliaFractal) { FractalRenderer(juliaFractal) }
            val juliaPainter = remember(juliaRenderer) { ComposableFractalPainter(juliaRenderer) }
            val juliaViewModel = remember(jp) { MainViewModel() }
            Window(
                onCloseRequest = { viewModel.juliaPoint = null },
                title = "Julia (${"%.3f".format(jp.re)} + ${"%.3f".format(jp.im)}i)",
            ) {
                App(juliaViewModel, juliaPainter)
            }
        }
    }
}
