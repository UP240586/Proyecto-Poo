// Hija de Inscripcion
public class InscripcionOrdinaria extends Inscripcion {
    String periodoEscolar;

    InscripcionOrdinaria(int id, int idAlumno, int idMateria, double calificacion, String periodoEscolar) {
        super(id, idAlumno, idMateria, calificacion);
        this.periodoEscolar = periodoEscolar;
    }
}
