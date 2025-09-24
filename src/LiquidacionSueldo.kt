import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.round

data class LiquidacionSueldo(
    val periodo: String,              // "YYYY-MM"
    val empleado: Empleado,
    val imponible: Double,
    val noImponible: Double,
    val descAfp: Double,
    val descSalud: Double,
    val descCesantia: Double,
    val totalDescuentos: Double,
    val sueldoLiquido: Double
) {
    fun resumen(): String {
        return buildString {
            appendLine("---- Liquidacion $periodo ----")
            appendLine("Empleado: ${empleado.nombre} (${empleado.rut})")
            appendLine("Sueldo base: ${ConsoleUtils.formatearMonto(empleado.sueldoBase)}")
            appendLine("Bonos imponibles: ${ConsoleUtils.formatearMonto(empleado.bonosImponibles)}")
            appendLine("Bonos no imponibles: ${ConsoleUtils.formatearMonto(empleado.bonosNoImponibles)}")
            appendLine("Imponible: ${ConsoleUtils.formatearMonto(imponible)}")
            appendLine("Descuento AFP (${(empleado.afp.tasa * 100)}%): ${ConsoleUtils.formatearMonto(descAfp)}")
            appendLine("Descuento Salud: ${ConsoleUtils.formatearMonto(descSalud)}")
            appendLine("Descuento Cesantia: ${ConsoleUtils.formatearMonto(descCesantia)}")
            appendLine("Total descuentos: ${ConsoleUtils.formatearMonto(totalDescuentos)}")
            appendLine("Sueldo liquido: ${ConsoleUtils.formatearMonto(sueldoLiquido)}")
            appendLine("-------------------------------")
        }
    }

    companion object {
        /**
         * Calcula y devuelve la liquidacion.
         * @param periodo formato "YYYY-MM". Si null -> usa mes actual.
         */
        fun calcular(
            periodo: String? = null,
            empleado: Empleado,
            tasaSalud: Double = 0.07,
            tasaCesantia: Double = 0.006
        ): LiquidacionSueldo {
            val per = periodo ?: LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
            val imponible = empleado.sueldoImponible()
            val noImponible = empleado.bonosNoImponibles
            val descAfp = imponible * empleado.afp.tasa
            val descSalud = imponible * tasaSalud
            val descCesantia = imponible * tasaCesantia
            val totalDescuentos = descAfp + descSalud + descCesantia
            val sueldoLiquido = imponible - totalDescuentos + noImponible

            // redondeo a centavos
            fun r(v: Double) = round(v * 100) / 100.0

            return LiquidacionSueldo(
                periodo = per,
                empleado = empleado,
                imponible = r(imponible),
                noImponible = r(noImponible),
                descAfp = r(descAfp),
                descSalud = r(descSalud),
                descCesantia = r(descCesantia),
                totalDescuentos = r(totalDescuentos),
                sueldoLiquido = r(sueldoLiquido)
            )
        }
    }
}
