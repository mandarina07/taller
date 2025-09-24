import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun main() {
    Repositorio.inicializarDatosDePrueba()
    menuPrincipal()
}

fun menuPrincipal() {
    while (true) {
        println()
        println("===== SISTEMA DE LIQUIDACIONES =====")
        println("1) Listar empleados")
        println("2) Agregar empleado")
        println("3) Generar liquidacion por RUT")
        println("4) Listar liquidaciones")
        println("5) Filtrar empleados por AFP (y ordenar por sueldo liquido)")
        println("6) Eliminar empleado")
        println("7) Mostrar total descuentos (todas las liquidaciones)")
        println("0) Salir")
        print("Seleccione una opcion: ")
        when (readLine()?.trim()) {
            "1" -> listarEmpleados()
            "2" -> agregarEmpleado()
            "3" -> generarLiquidacionPorRut()
            "4" -> listarLiquidaciones()
            "5" -> filtrarYOrdenarPorAFP()
            "6" -> eliminarEmpleado()
            "7" -> mostrarTotalDescuentos()
            "0" -> {
                println("Saliendo...")
                return
            }
            else -> println("Opcion invalida.")
        }
    }
}

fun listarEmpleados() {
    if (Repositorio.empleados.isEmpty()) {
        println("No hay empleados registrados.")
    } else {
        println("---- Empleados registrados ----")
        Repositorio.empleados.forEach { e ->
            println("${e.rut} - ${e.nombre} | Sueldo base: ${ConsoleUtils.formatearMonto(e.sueldoBase)} | AFP: ${e.afp.nombre}")
        }
    }
    ConsoleUtils.pause()
}

fun agregarEmpleado() {
    println("== Agregar empleado ==")
    val rut = ConsoleUtils.leerLineaNoVacia("RUT")
    val nombre = ConsoleUtils.leerLineaNoVacia("Nombre")
    val sueldoBase = ConsoleUtils.leerDouble("Sueldo base", allowZeroOrNegative = false)
    println("Seleccione AFP:")
    Repositorio.afps.forEachIndexed { i, afp -> println("${i + 1}) ${afp.nombre} (tasa: ${afp.tasa})") }
    val afpIndex = (ConsoleUtils.leerInt("Numero AFP") - 1).coerceIn(0, Repositorio.afps.size - 1)
    val afp = Repositorio.afps[afpIndex]

    println("== Direccion ==")
    val calle = ConsoleUtils.leerLineaNoVacia("Calle")
    val numero = ConsoleUtils.leerInt("Numero")
    val ciudad = ConsoleUtils.leerLineaNoVacia("Ciudad")
    val region = ConsoleUtils.leerLineaNoVacia("Region")
    val bonosImponibles = ConsoleUtils.leerDouble("Bonos imponibles (0 si no tiene)")
    val bonosNoImponibles = ConsoleUtils.leerDouble("Bonos no imponibles (0 si no tiene)")

    val direccion = Direccion(calle, numero, ciudad, region)
    val empleado = Empleado(rut, nombre, sueldoBase, afp, direccion, bonosImponibles, bonosNoImponibles)
    Repositorio.empleados.add(empleado)
    println("Empleado agregado correctamente.")
    ConsoleUtils.pause()
}

fun generarLiquidacionPorRut() {
    val rut = ConsoleUtils.leerLineaNoVacia("Ingrese RUT del empleado para generar la liquidacion")
    val empleado = Repositorio.empleados.find { it.rut == rut }
    if (empleado == null) {
        println("Empleado no encontrado con RUT: $rut")
        ConsoleUtils.pause()
        return
    }
    val periodo = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
    val liquid = LiquidacionSueldo.calcular(periodo = periodo, empleado = empleado)
    Repositorio.liquidaciones.add(liquid)
    println("Liquidacion generada:")
    println(liquid.resumen())
    ConsoleUtils.pause()
}

fun listarLiquidaciones() {
    if (Repositorio.liquidaciones.isEmpty()) {
        println("No hay liquidaciones registradas.")
    } else {
        println("---- Liquidaciones ----")
        Repositorio.liquidaciones.forEach { l ->
            println(l.resumen())
        }
    }
    ConsoleUtils.pause()
}

fun filtrarYOrdenarPorAFP() {
    if (Repositorio.afps.isEmpty()) {
        println("No hay AFPs cargadas.")
        return
    }
    println("Seleccione AFP para filtrar:")
    Repositorio.afps.forEachIndexed { i, a -> println("${i + 1}) ${a.nombre}") }
    val idx = (ConsoleUtils.leerInt("Numero AFP") - 1).coerceIn(0, Repositorio.afps.size - 1)
    val afpSeleccionada = Repositorio.afps[idx]

    // Generamos liquidaciones temporales para ordenar por sueldo liquido actual
    val periodo = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
    val empleadosFiltrados = Repositorio.empleados.filter { it.afp.nombre == afpSeleccionada.nombre }
    if (empleadosFiltrados.isEmpty()) {
        println("No hay empleados asociados a ${afpSeleccionada.nombre}")
        ConsoleUtils.pause()
        return
    }

    val pares = empleadosFiltrados.map { e -> e to LiquidacionSueldo.calcular(periodo = periodo, empleado = e) }
    val ordenadosDesc = pares.sortedByDescending { it.second.sueldoLiquido }

    println("Empleados de ${afpSeleccionada.nombre} ordenados por sueldo liquido (mayor a menor):")
    ordenadosDesc.forEach { (emp, liq) ->
        println("${emp.rut} - ${emp.nombre} | Sueldo liquido estimado: ${ConsoleUtils.formatearMonto(liq.sueldoLiquido)}")
    }
    ConsoleUtils.pause()
}

fun eliminarEmpleado() {
    val rut = ConsoleUtils.leerLineaNoVacia("Ingrese RUT del empleado a eliminar")
    val removed = Repositorio.empleados.removeIf { it.rut == rut }
    if (removed) {
        // opcional: eliminar liquidaciones asociadas
        Repositorio.liquidaciones.removeAll { it.empleado.rut == rut }
        println("Empleado eliminado (y liquidaciones asociadas borradas).")
    } else {
        println("No se encontro empleado con RUT $rut")
    }
    ConsoleUtils.pause()
}

fun mostrarTotalDescuentos() {
    if (Repositorio.liquidaciones.isEmpty()) {
        println("No hay liquidaciones registradas.")
    } else {
        val total = Repositorio.liquidaciones.sumByDouble { it.totalDescuentos }
        println("Total descuentos (suma de todas las liquidaciones): ${ConsoleUtils.formatearMonto(total)}")
    }
    ConsoleUtils.pause()
}
