// Hija de Alumno
public class AlumnoIrregular extends Alumno {
    int materiasReprobadas;

    AlumnoIrregular(int id, String nombre, int edad, String matricula, int materiasReprobadas) {
        super(id, nombre, edad, matricula);
        this.materiasReprobadas = materiasReprobadas;
    }
}
