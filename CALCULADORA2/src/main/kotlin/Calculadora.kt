// Creamos una clase llamada Calculadora
// Una clase es como un plano o molde para crear objetos.
class Calculadora {
    // ATRIBUTOS
    // Lista donde iremos guardando todas las operaciones.
    // Lista puede modificarse mutableListOf()
    // los atributos son privados solo la clase puede acceder a ella

    private val historial = mutableListOf<String>()
    // MAPA DE OPERACIONES
    private val operaciones: Map<String, (Double, Double) -> Double> = mapOf(
        "+" to { a, b -> a + b },
        "-" to { a, b -> a - b },
        "*" to { a, b -> a * b },
        "/" to { a, b -> if (b != 0.0) a / b else throw ArithmeticException("Division por cero") },
        "^" to { a, b -> Math.pow(a, b) }
    )

    fun ejecutar() {
        println("=======CALCULADORA========")
        while (true) {
            println("\n1. Calcular ")
            println("2. Ver historial ")
            println("3. Limpiar historial ")
            println("4. Salir ")
            println("Opciones: ")

            when (readlnOrNull()?.toIntOrNull()) {
                1 -> realizarOperacion()
                2 -> mostrarHistorial()
                3 -> {
                    historial.clear()
                    println("Historial Limpiado")
                }
                4 -> {
                    println("Hasta luego!")
                    return
                }
                else -> println("Opcion no valida")
            }
        }
    }

    private fun realizarOperacion() {
        try {
            print("Ingresa el primer numero")
            val a = readlnOrNull()?.toDoubleOrNull() ?: throw NumberFormatException()
            print("Ingresa la operacion (+, -, *, /, ^): ")
            val op = readlnOrNull() ?: throw IllegalArgumentException()
            print("Ingresa el segundo numero")
            val b = readlnOrNull()?.toDoubleOrNull() ?: throw NumberFormatException()

            val operacion = operaciones[op] ?: throw IllegalArgumentException("Operacion no soportada")
            val resultado = operacion(a, b)
            val registro = "$a $op $b = $resultado"

            historial.add(registro)
            println("Resultado: $resultado")
        } catch (e: NumberFormatException) {
            println("Entrada no valida")
        } catch (e: ArithmeticException) {
            println(e.message)
        } catch (e: IllegalArgumentException) {
            println(e.message)
        }
    }

    private fun mostrarHistorial() {
        if (historial.isEmpty()) {
            println("Historial vacio")
        } else {
            println("=====HISTORIAL=====")
            historial.forEachIndexed { indice, operacion ->
                println("${indice + 1}. $operacion")
            }
        }
    }
}

fun main() {
    Calculadora().ejecutar()
}
