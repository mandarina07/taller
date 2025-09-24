data class Empleado(
    val rut: String,
    val nombre: String,
    val sueldoBase: Double,
    val afp: AFP,
    val direccion: Direccion,
    var bonosImponibles: Double = 0.0,
    var bonosNoImponibles: Double = 0.0
) {
    fun sueldoImponible(): Double = sueldoBase + bonosImponibles
}
