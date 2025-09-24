import java.text.NumberFormat
import java.util.Locale

object ConsoleUtils {
    private val localeCL = Locale("es", "CL")

    fun leerLineaNoVacia(prompt: String): String {
        while (true) {
            print("$prompt: ")
            val line = readLine()?.trim()
            if (!line.isNullOrEmpty()) return line
            println("Entrada vacia. Intente de nuevo.")
        }
    }

    fun leerDouble(prompt: String, allowZeroOrNegative: Boolean = true): Double {
        while (true) {
            print("$prompt: ")
            val raw = readLine()
            val v = raw?.replace(",", ".")?.toDoubleOrNull()
            if (v != null) {
                if (!allowZeroOrNegative && v <= 0.0) {
                    println("Ingrese un numero mayor que 0.")
                } else return v
            } else {
                println("Entrada invalida. Ingrese un numero (ej: 123456.78).")
            }
        }
    }

    fun leerInt(prompt: String): Int {
        while (true) {
            print("$prompt: ")
            val raw = readLine()
            val v = raw?.toIntOrNull()
            if (v != null) return v
            println("Entrada invalida. Ingrese un entero.")
        }
    }

    fun formatearMonto(v: Double): String {
        val nf = NumberFormat.getInstance(localeCL)
        nf.maximumFractionDigits = 0
        nf.minimumFractionDigits = 0
        return "$ ${nf.format(v)}"
    }

    fun pause() {
        println("Presiona ENTER para continuar...")
        readLine()
    }
}
