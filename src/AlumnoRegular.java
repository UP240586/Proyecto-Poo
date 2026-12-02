// Hija de Alumno
public class AlumnoRegular extends Alumno {
    double promedioMinimo;

    AlumnoRegular(int id, String nombre, int edad, String matricula, double promedioMinimo) {
        super(id, nombre, edad, matricula);
        this.promedioMinimo = promedioMinimo;
    }
}
