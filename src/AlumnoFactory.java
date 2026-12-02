// PATRON FACTORY: aqui se decide que tipo de Alumno crear.
// Se usa al registrar un alumno nuevo (id = 0) y tambien al leer filas de la base de datos.
public class AlumnoFactory {

    // tipo 1 = Regular, tipo 2 = Irregular
    // Cada tipo usa solo el dato que le corresponde; el otro se ignora.
    static Alumno crear(int tipo, int id, String nombre, int edad, String matricula,
                        double promedioMinimo, int materiasReprobadas) {
        if (tipo == 1) {
            return new AlumnoRegular(id, nombre, edad, matricula, promedioMinimo);
        }
        if (tipo == 2) {
            return new AlumnoIrregular(id, nombre, edad, matricula, materiasReprobadas);
        }
        return null; // tipo no valido
    }
}
