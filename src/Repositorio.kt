object Repositorio {
    val afps: MutableList<AFP> = mutableListOf()
    val empleados: MutableList<Empleado> = mutableListOf()
    val liquidaciones: MutableList<LiquidacionSueldo> = mutableListOf()

    fun inicializarDatosDePrueba() {
        // AFPs de ejemplo
        if (afps.isEmpty()) {
            afps.add(AFP("AFP Provida", 0.114))
            afps.add(AFP("AFP Habitat", 0.114))
            afps.add(AFP("AFP Modelo", 0.114))
        }

        // Empleados de ejemplo (solo si no hay empleados cargados)
        if (empleados.isEmpty()) {
            val dir1 = Direccion("Alameda", 100, "Santiago", "Metropolitana")
            val dir2 = Direccion("2 Sur", 45, "Talca", "Maule")
            val dir3 = Direccion("Balmaceda", 12, "Concepcion", "Biobio")

            empleados.add(
                Empleado("12.345.678-9", "Ana Perez", sueldoBase = 1_000_000.0, afp = afps[0], direccion = dir1, bonosImponibles = 100_000.0, bonosNoImponibles = 50_000.0)
            )
            empleados.add(
                Empleado("11.222.333-4", "Juan Gomez", sueldoBase = 800_000.0, afp = afps[1], direccion = dir2, bonosImponibles = 50_000.0, bonosNoImponibles = 20_000.0)
            )
            empleados.add(
                Empleado("22.333.444-5", "Maria Ruiz", sueldoBase = 1_200_000.0, afp = afps[2], direccion = dir3, bonosImponibles = 0.0, bonosNoImponibles = 30_000.0)
            )
        }
    }
}
