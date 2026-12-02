// PATRON FACTORY: decide que tipo de Inscripcion crear.
public class InscripcionFactory {

    // tipo 1 = Ordinaria, tipo 2 = Remota
    static Inscripcion crear(int tipo, int id, int idAlumno, int idMateria, double calificacion,
                             String periodoEscolar, String plataformaVirtual) {
        if (tipo == 1) {
            return new InscripcionOrdinaria(id, idAlumno, idMateria, calificacion, periodoEscolar);
        }
        if (tipo == 2) {
            return new InscripcionRemota(id, idAlumno, idMateria, calificacion, plataformaVirtual);
        }
        return null; // tipo no valido
    }
}
