import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import kotlin.random.Random

class DadosDoblesGrafico : JFrame("Dado Virtual - Dos Dados") {
    private val panelDado1 = PanelDadoDoble()
    private val panelDado2 = PanelDadoDoble()
    private val lblResultado = JLabel("Presiona el boton para lanzar", SwingConstants.CENTER).apply {
        font = Font("Arial", Font.BOLD, 24)
        foreground = Color.DARK_GRAY
    }
    private val btnLanzar = JButton("LANZAR DADOS").apply {
        font = Font("Arial", Font.BOLD, 20)
        background = Color(76, 175, 80)
        foreground = Color.WHITE
        preferredSize = Dimension(220, 50)
        addActionListener { lanzarDados() }
    }

    init {
        layout = BorderLayout(20, 20)
        background = Color.WHITE

        val panelDados = JPanel(FlowLayout(FlowLayout.CENTER, 25, 20)).apply {
            background = Color.WHITE
            add(panelDado1)
            add(panelDado2)
        }

        val panelBoton = JPanel().apply {
            background = Color.WHITE
            add(btnLanzar)
        }

        add(lblResultado, BorderLayout.NORTH)
        add(panelDados, BorderLayout.CENTER)
        add(panelBoton, BorderLayout.SOUTH)

        defaultCloseOperation = EXIT_ON_CLOSE
        size = Dimension(650, 430)
        setLocationRelativeTo(null)
        isVisible = true
    }

    private fun lanzarDados() {
        val resultado1 = Random.nextInt(from = 1, until = 7)
        val resultado2 = Random.nextInt(from = 1, until = 7)

        panelDado1.numero = resultado1
        panelDado2.numero = resultado2
        lblResultado.text = "Resultado: $resultado1 + $resultado2 = ${resultado1 + resultado2}"
    }
}

class PanelDadoDoble : JPanel() {
    var numero = 1
        set(value) {
            field = value
            repaint()
        }

    init {
        preferredSize = Dimension(250, 250)
        background = Color.WHITE
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2d = g as Graphics2D
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        val size = 170
        val x = (width - size) / 2
        val y = (height - size) / 2

        g2d.color = Color.WHITE
        g2d.fillRoundRect(x, y, size, size, 30, 30)
        g2d.color = Color.BLACK
        g2d.drawRoundRect(x, y, size, size, 30, 30)

        pintarPuntos(g2d, x, y, size)
    }

    private fun pintarPuntos(g2d: Graphics2D, x: Int, y: Int, size: Int) {
        val margen = size / 4
        val centro = size / 2
        val punto = 24

        val izquierda = x + margen
        val derecha = x + size - margen
        val arriba = y + margen
        val abajo = y + size - margen
        val medioX = x + centro
        val medioY = y + centro

        when (numero) {
            1 -> pintarPunto(g2d, medioX, medioY, punto)
            2 -> {
                pintarPunto(g2d, izquierda, arriba, punto)
                pintarPunto(g2d, derecha, abajo, punto)
            }
            3 -> {
                pintarPunto(g2d, izquierda, arriba, punto)
                pintarPunto(g2d, medioX, medioY, punto)
                pintarPunto(g2d, derecha, abajo, punto)
            }
            4 -> {
                pintarPunto(g2d, izquierda, arriba, punto)
                pintarPunto(g2d, derecha, arriba, punto)
                pintarPunto(g2d, izquierda, abajo, punto)
                pintarPunto(g2d, derecha, abajo, punto)
            }
            5 -> {
                pintarPunto(g2d, izquierda, arriba, punto)
                pintarPunto(g2d, derecha, arriba, punto)
                pintarPunto(g2d, medioX, medioY, punto)
                pintarPunto(g2d, izquierda, abajo, punto)
                pintarPunto(g2d, derecha, abajo, punto)
            }
            6 -> {
                pintarPunto(g2d, izquierda, arriba, punto)
                pintarPunto(g2d, derecha, arriba, punto)
                pintarPunto(g2d, izquierda, medioY, punto)
                pintarPunto(g2d, derecha, medioY, punto)
                pintarPunto(g2d, izquierda, abajo, punto)
                pintarPunto(g2d, derecha, abajo, punto)
            }
        }
    }

    private fun pintarPunto(g2d: Graphics2D, centroX: Int, centroY: Int, size: Int) {
        val radio = size / 2
        g2d.color = Color.BLACK
        g2d.fillOval(centroX - radio, centroY - radio, size, size)
    }
}

fun main() {
    SwingUtilities.invokeLater {
        DadosDoblesGrafico()
    }
}
