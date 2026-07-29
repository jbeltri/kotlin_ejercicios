import java.awt.BorderLayout
import java.awt.Font
import java.awt.GridLayout
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JTextField
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.WindowConstants

// Clase principal
class GeneradorSaludos2 : JFrame() {
    private val txtNombre = JTextField(20)
    private val btnSaludar = JButton("Saludar")
    private val lblResultado = JLabel("", SwingConstants.CENTER)

    init {
        title = "Generador de saludos"
        defaultCloseOperation = EXIT_ON_CLOSE
        layout = BorderLayout(10, 10)

        // Estilos de tipografia
        lblResultado.font = Font("Arial", Font.BOLD, 20)
        txtNombre.font = Font("Arial", Font.ITALIC, 15)
        btnSaludar.font = Font("Arial", Font.BOLD, 18)

        // Panel superior
        val panelSuperior = JPanel(GridLayout(2, 1, 5, 25))
        panelSuperior.add(JLabel("Escribe tu nombre"))
        panelSuperior.add(txtNombre)

        // Panel inferior
        val panelInferior = JPanel()
        panelInferior.add(btnSaludar)

        // Organizar los paneles en frame
        add(panelSuperior, BorderLayout.NORTH)
        add(lblResultado, BorderLayout.CENTER)
        add(panelInferior, BorderLayout.SOUTH)

        // Agregar accion al boton
        btnSaludar.addActionListener { saludar() }
        rootPane.defaultButton = btnSaludar

        setSize(600, 400)
        setLocationRelativeTo(null)
    }

    private fun saludar() {
        val nombre = txtNombre.text.trim()

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Escribe tu nombre.",
                "Nombre requerido",
                JOptionPane.WARNING_MESSAGE
            )
            txtNombre.requestFocus()
            return
        }

        lblResultado.text = "Buenas, espero que estes bien, $nombre!"
    }
}

fun main() {
    SwingUtilities.invokeLater {
        GeneradorSaludos2().isVisible = true
    }
}
