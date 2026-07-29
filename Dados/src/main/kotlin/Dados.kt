import kotlin.random.Random


fun main() {
    println("___________LANZAMIENTO DE DADOS___________________")
    println("_".repeat(50))

    while (true) {
        println("Presiona ENTER para lanzar los dados o escribe 'SALIR' para terminar")
        val input = readlnOrNull()?.trim()?.lowercase()

        if (input == "salir") {
            println("Gracias por jugar, vuelve cuando quieras")
            break
        } else {
            println("DADOS LANZADOS")
            val resultado1 = Random.nextInt(from = 1, until = 7)
            val resultado2 = Random.nextInt(from = 1, until = 7)

            mostrarDado(resultado1)
            mostrarDado(resultado2)
            println("Resultado: $resultado1 y $resultado2")
        }
    }
}

fun mostrarDado(numero: Int) {
    val caras = mapOf(
        1 to """
            +-------+ 
            |       |
            |   O   |
            |       |
            +-------+
        """.trimIndent(),
        2 to """
            +-------+
            | O     |
            |       |
            |     O |
            +-------+
        """.trimIndent(),
        3 to """
            +-------+
            | O     |
            |   O   |
            |     O |
            +-------+
        """.trimIndent(),
        4 to """
            +-------+
            | O   O |
            |       |
            | O   O |
            +-------+
        """.trimIndent(),
        5 to """
            +-------+
            | O   O |
            |   O   |
            | O   O |
            +-------+
        """.trimIndent(),
        6 to """
            +-------+
            | O   O |
            | O   O |
            | O   O |
            +-------+
        """.trimIndent()
    )

    println(caras[numero] ?: "Numero de dado invalido: $numero")
}
