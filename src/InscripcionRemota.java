// Hija de Inscripcion
public class InscripcionRemota extends Inscripcion {
    String plataformaVirtual;

    InscripcionRemota(int id, int idAlumno, int idMateria, double calificacion, String plataformaVirtual) {
        super(id, idAlumno, idMateria, calificacion);
        this.plataformaVirtual = plataformaVirtual;
    }
}
