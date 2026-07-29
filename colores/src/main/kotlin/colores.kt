package colores

import java.awt.BorderLayout
import java.awt.Color as AwtColor
import java.awt.Dimension
import java.awt.Font
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.GridLayout
import java.awt.Insets
import kotlin.math.roundToInt
import javax.swing.BorderFactory
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JSlider
import javax.swing.SwingConstants
import javax.swing.SwingUtilities


/*
*   Data class que representa un color en el espacio RGB
 */

data class Color(val red: Int, val green: Int, val blue: Int) : ColorOperations<Color> {
    //validación del bloque ini (se ejecuta al crear la instancia)
    init {
        require(red in 0..255)
        require(green in 0..255)
        require(blue in 0..255)


    }
    /**
     *
     * Crear funcion que mezcle colores
     */
    override fun mix(other: Color): Color = Color(
        (red + other.red) / 2,
        (green + other.green) / 2,
        (blue + other.blue) / 2
    )

    override operator fun plus(other: Color): Color = Color(
        (red + other.red).coerceIn(0, 255),
        (green + other.green).coerceIn(0, 255),
        (blue + other.blue).coerceIn(0, 255)
    )

    override fun toRgbString(): String =
        "rgb($red, $green, $blue)"

    override fun toHex(): String =
        "#${red.toHex()}${green.toHex()}${blue.toHex()}"

    fun toHexString(): String =
        toHex()

    private fun Int.toHex(): String =
        toString(16).padStart(2, '0').uppercase()

    companion object {
        val RED = Color(255, 0, 0)
        val GREEN = Color(0, 255, 0)
        val BLUE = Color(0, 0, 255)
        val BLACK = Color(0, 0, 0)
        val WHITE = Color(255, 255, 255)
    }
}

enum class ColorName(val color: Color) {
    ROJO(Color.RED),
    VERDE(Color.GREEN),
    AZUL(Color.BLUE),
    AMARILLO(Color(255, 255, 0)),
    CIAN(Color(0, 255, 255)),
    MAGENTA(Color(255, 0, 255)),
    NEGRO(Color.BLACK),
    BLANCO(Color.WHITE)
}

// Genera una paleta interpolando (degradado) entre dos colores.
fun generateColorPalette(start: Color, end: Color, steps: Int): List<Color> {
    require(steps >= 2) {
        "Se necesitan al menos 2 pasos para generar una paleta"
    }

    val stepRed = (end.red - start.red).toDouble() / (steps - 1)
    val stepGreen = (end.green - start.green).toDouble() / (steps - 1)
    val stepBlue = (end.blue - start.blue).toDouble() / (steps - 1)

    return (0 until steps).map { i ->
        Color(
            red = (start.red + stepRed * i).roundToInt(),
            green = (start.green + stepGreen * i).roundToInt(),
            blue = (start.blue + stepBlue * i).roundToInt()
        )
    }
}

private fun consoleDemo() {
    val red = Color.RED
    val blue = Color.BLUE

    val purple = red.mix(blue)
    println("Mezcla de rojo y azul: ${purple.toHex()} (${purple.toRgbString()})")

    val brightRed = red + Color(50, 0, 0)
    println("Rojo más brillante: ${brightRed.toHex()}")

    val amarillo = ColorName.AMARILLO.color
    println("Amarillo predefinido: ${amarillo.toHex()}")

    val palette = generateColorPalette(Color.RED, Color.GREEN, 5)
    println("\nPaleta rojo -> verde (5 pasos):")
    palette.forEach { println(it.toHex()) }

    println("\nColores predefinidos en ColorName:")
    ColorName.values().forEach {
        println("${it.name}: ${it.color.toHex()}")
    }
}

private data class ColorControls(
    val panel: JPanel,
    val redSlider: JSlider,
    val greenSlider: JSlider,
    val blueSlider: JSlider,
    val preview: JPanel,
    val valueLabel: JLabel
) {
    fun color(): Color =
        Color(redSlider.value, greenSlider.value, blueSlider.value)
}

fun main() {
    SwingUtilities.invokeLater {
        showColorMixerUi()
    }
}

private fun showColorMixerUi() {
    val firstColorControls = createColorControls("Color 1", Color.RED)
    val secondColorControls = createColorControls("Color 2", Color.BLUE)
    val mixedPreview = JPanel().apply {
        preferredSize = Dimension(260, 130)
        border = BorderFactory.createLineBorder(AwtColor.DARK_GRAY)
    }
    val mixedLabel = JLabel("", SwingConstants.CENTER).apply {
        font = font.deriveFont(Font.BOLD, 18f)
    }

    fun updateMixedColor() {
        updateColorPreview(firstColorControls)
        updateColorPreview(secondColorControls)

        val mixed = firstColorControls.color().mix(secondColorControls.color())
        mixedPreview.background = mixed.toAwtColor()
        mixedLabel.text = "Mixed: ${mixed.toHex()}  ${mixed.toRgbString()}"
    }

    listOf(
        firstColorControls.redSlider,
        firstColorControls.greenSlider,
        firstColorControls.blueSlider,
        secondColorControls.redSlider,
        secondColorControls.greenSlider,
        secondColorControls.blueSlider
    ).forEach { slider ->
        slider.addChangeListener { updateMixedColor() }
    }

    val controlsPanel = JPanel(GridLayout(1, 2, 12, 0)).apply {
        add(firstColorControls.panel)
        add(secondColorControls.panel)
    }

    val resultPanel = JPanel(BorderLayout(0, 8)).apply {
        border = BorderFactory.createTitledBorder("Result")
        add(mixedPreview, BorderLayout.CENTER)
        add(mixedLabel, BorderLayout.SOUTH)
    }

    val content = JPanel(BorderLayout(12, 12)).apply {
        border = BorderFactory.createEmptyBorder(12, 12, 12, 12)
        add(controlsPanel, BorderLayout.CENTER)
        add(resultPanel, BorderLayout.SOUTH)
    }

    updateMixedColor()

    JFrame("Color Mixer").apply {
        defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        contentPane = content
        minimumSize = Dimension(760, 520)
        setLocationRelativeTo(null)
        isVisible = true
    }
}

private fun createColorControls(title: String, initialColor: Color): ColorControls {
    val redSlider = createSlider(initialColor.red)
    val greenSlider = createSlider(initialColor.green)
    val blueSlider = createSlider(initialColor.blue)
    val preview = JPanel().apply {
        preferredSize = Dimension(220, 90)
        border = BorderFactory.createLineBorder(AwtColor.DARK_GRAY)
    }
    val valueLabel = JLabel("", SwingConstants.CENTER).apply {
        font = font.deriveFont(Font.BOLD)
    }
    val panel = JPanel(GridBagLayout()).apply {
        border = BorderFactory.createTitledBorder(title)
    }

    addSliderRow(panel, 0, "Red", redSlider)
    addSliderRow(panel, 1, "Green", greenSlider)
    addSliderRow(panel, 2, "Blue", blueSlider)

    panel.add(preview, GridBagConstraints().apply {
        gridx = 0
        gridy = 3
        gridwidth = 3
        fill = GridBagConstraints.HORIZONTAL
        insets = Insets(12, 8, 4, 8)
    })
    panel.add(valueLabel, GridBagConstraints().apply {
        gridx = 0
        gridy = 4
        gridwidth = 3
        fill = GridBagConstraints.HORIZONTAL
        insets = Insets(4, 8, 8, 8)
    })

    return ColorControls(panel, redSlider, greenSlider, blueSlider, preview, valueLabel)
}

private fun createSlider(value: Int): JSlider =
    JSlider(0, 255, value).apply {
        majorTickSpacing = 64
        minorTickSpacing = 16
        paintTicks = true
    }

private fun addSliderRow(panel: JPanel, row: Int, name: String, slider: JSlider) {
    val valueLabel = JLabel(slider.value.toString(), SwingConstants.RIGHT).apply {
        preferredSize = Dimension(36, 24)
    }
    slider.addChangeListener {
        valueLabel.text = slider.value.toString()
    }

    panel.add(JLabel(name), GridBagConstraints().apply {
        gridx = 0
        gridy = row
        anchor = GridBagConstraints.WEST
        insets = Insets(8, 8, 4, 8)
    })
    panel.add(slider, GridBagConstraints().apply {
        gridx = 1
        gridy = row
        weightx = 1.0
        fill = GridBagConstraints.HORIZONTAL
        insets = Insets(8, 0, 4, 8)
    })
    panel.add(valueLabel, GridBagConstraints().apply {
        gridx = 2
        gridy = row
        anchor = GridBagConstraints.EAST
        insets = Insets(8, 0, 4, 8)
    })
}

private fun updateColorPreview(controls: ColorControls) {
    val color = controls.color()
    controls.preview.background = color.toAwtColor()
    controls.valueLabel.text = "${color.toHex()}  ${color.toRgbString()}"
}

private fun Color.toAwtColor(): AwtColor =
    AwtColor(red, green, blue)
