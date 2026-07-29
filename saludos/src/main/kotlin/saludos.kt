/*
 * GENERADOR DE SALUDOS_2
 * Boton de limpiar
 * Primera letra del nombre en mayuscula
 * Muestra la fecha y la hora
 * El nombre sera de maximo 20 caracteres
 * Saludar con ENTER
 */

import java.awt.BorderLayout
import java.awt.Font
import java.awt.GridLayout
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JTextField
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.WindowConstants
import javax.swing.text.AttributeSet
import javax.swing.text.DocumentFilter
import javax.swing.text.PlainDocument

// Clase principal
class GeneradorSaludos : JFrame() {
    private val txtNombre = JTextField(20)
    private val btnSaludar = JButton("Saludar")
    private val btnLimpiar = JButton("Limpiar")
    private val lblResultado = JLabel("Escribe tu nombre", SwingConstants.CENTER)
    private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")

    init {
        title = "Generador de saludos"
        defaultCloseOperation = WindowConstants.EXIT_ON_CLOSE
        // Utilizar BorderLayout --> margen
        layout = BorderLayout(10, 10)

        // Estilos tipografia
        lblResultado.font = Font("Arial", Font.BOLD, 20)
        txtNombre.font = Font("Arial", Font.ITALIC, 15)
        btnSaludar.font = Font("Arial", Font.BOLD, 18)
        btnLimpiar.font = Font("Arial", Font.BOLD, 18)

        limitarCaracteres(txtNombre, 20)

        // Panel superior
        val panelSuperior = JPanel(GridLayout(2, 1, 5, 25))
        panelSuperior.add(JLabel("Escribe tu nombre"))
        panelSuperior.add(txtNombre)

        // Panel inferior
        val panelInferior = JPanel()
        panelInferior.add(btnSaludar)
        panelInferior.add(btnLimpiar)

        // Organizar los paneles en frame
        add(panelSuperior, BorderLayout.NORTH)
        add(lblResultado, BorderLayout.CENTER)
        add(panelInferior, BorderLayout.SOUTH)

        // Agregar acciones a los botones
        btnSaludar.addActionListener { saludar() }
        btnLimpiar.addActionListener { limpiar() }
        rootPane.defaultButton = btnSaludar

        setSize(600, 400)
        setLocationRelativeTo(null)
    }

    private fun saludar() {
        val nombre = formatearNombre(txtNombre.text.trim())

        if (nombre.isEmpty()) {
            lblResultado.text = "Por favor ingresa tu nombre"
            txtNombre.requestFocus()
            return
        }

        val fechaHora = LocalDateTime.now().format(formatoFecha)
        lblResultado.text = "Buenas, $nombre! $fechaHora"
    }

    private fun limpiar() {
        txtNombre.text = ""
        lblResultado.text = "Escribe tu nombre"
        txtNombre.requestFocus()
    }

    private fun formatearNombre(nombre: String): String {
        if (nombre.isEmpty()) {
            return nombre
        }

        return nombre.first().uppercase() + nombre.drop(1).lowercase()
    }

    private fun limitarCaracteres(campo: JTextField, maximo: Int) {
        val documento = campo.document as PlainDocument
        documento.documentFilter = object : DocumentFilter() {
            override fun insertString(
                fb: FilterBypass,
                offset: Int,
                string: String?,
                attr: AttributeSet?
            ) {
                if (string != null && fb.document.length + string.length <= maximo) {
                    super.insertString(fb, offset, string, attr)
                }
            }

            override fun replace(
                fb: FilterBypass,
                offset: Int,
                length: Int,
                text: String?,
                attrs: AttributeSet?
            ) {
                val nuevoTamano = fb.document.length - length + (text?.length ?: 0)

                if (nuevoTamano <= maximo) {
                    super.replace(fb, offset, length, text, attrs)
                }
            }
        }
    }
}

fun main() {
    SwingUtilities.invokeLater {
        GeneradorSaludos().isVisible = true
    }
}
