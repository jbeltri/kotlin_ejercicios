import kotlin.random.Random

data class Clima(
    val ciudad: String,
    val temperatura: Double,
    val humedad: Int,
    val condicion: String,
    val viento: Double
) {
    fun descripcion(): String {
        val sensacion = when {
            temperatura < 0 -> "Muy frio"
            temperatura < 15 -> "Fresco"
            temperatura < 25 -> "Agradable"
            temperatura < 35 -> "Caluroso"
            else -> "Muy caluroso"
        }

        return "$ciudad: $condicion, $sensacion, ${"%.1f".format(temperatura)} C, humedad $humedad%, viento ${"%.1f".format(viento)} Km/h"
    }
}

class SistemaClima {
    private val ciudades = listOf("Madrid", "Barcelona", "Sevilla", "Bilbao")
    private val condiciones = listOf("Soleado", "Parcialmente soleado", "Nublado", "Lluvioso", "Tormenta")

    private fun generarClima(ciudad: String): Clima {
        return Clima(
            ciudad = ciudad,
            temperatura = Random.nextDouble(from = -5.0, until = 40.0),
            humedad = Random.nextInt(from = 20, until = 100),
            condicion = condiciones.random(),
            viento = Random.nextDouble(from = 0.0, until = 60.0)
        )
    }

    fun ejecutar() {
        println("============= SISTEMA CLIMATICO =============")

        while (true) {
            println()
            println("1. Ver clima de una ciudad")
            println("2. Ver clima de todas las ciudades")
            println("3. Convertir temperatura (C/F)")
            println("4. Salir")
            print("Opcion: ")

            when (readlnOrNull()?.trim()?.toIntOrNull()) {
                1 -> climaCiudad()
                2 -> climaTodas()
                3 -> convertirTemperatura()
                4 -> {
                    println("Saliendo del sistema climatico...")
                    return
                }

                else -> println("Opcion no valida")
            }
        }
    }

    private fun climaCiudad() {
        println("Ciudades disponibles: ${ciudades.joinToString()}")
        print("Ingresa ciudad")
        val ciudad = readlnOrNull()?.trim() ?: return

        if (ciudad in ciudades) {
            val clima = generarClima(ciudad)
            println("\n Clima en ${clima.ciudad}")
            println("${String.format("%.1f", clima.temperatura)} \u00B0C")
            println("Humedad: ${clima.humedad} %")
            println(clima.descripcion())
        } else {
            println("Ciudad no encontrada")
        }
    }

    private fun climaTodas() {
        println("\n ===CLIMA DE TODAS LAS CIUDADES ====")
        ciudades.forEach { ciudad ->
            val clima = generarClima(ciudad)
            println("\n Clima en ${clima.ciudad}: ${String.format("%.1f", clima.temperatura)} \u00B0C ${clima.condicion}")
        }
    }

    private fun convertirTemperatura() {
        print("Ingresa temperatura")
        val temp = readlnOrNull()?.trim()?.toDoubleOrNull() ?: return

        println("\nConvertir a (F/C): ")
        when (readlnOrNull()?.trim()?.uppercase()) {
            "F" -> println("${String.format("%.1f", temp)} C = ${String.format("%.1f", temp * 9 / 5 + 32)} \u00B0F")
            "C" -> println("${String.format("%.1f", temp)} F = ${String.format("%.1f", (temp - 32) * 5 / 9)} \u00B0C")
            else -> println("Opcion invalida")
        }
    }
}

fun main() {
    SistemaClima().ejecutar()
}
