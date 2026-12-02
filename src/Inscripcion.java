// Entidad de relacion: Inscripcion (tabla Inscripcion, conecta Alumno con Materia)
public class Inscripcion {
    int id; // id de la fila en la base de datos (se usa para actualizar la calificacion)
    int idAlumno;
    int idMateria;
    double calificacion;

    Inscripcion(int id, int idAlumno, int idMateria, double calificacion) {
        this.id = id;
        this.idAlumno = idAlumno;
        this.idMateria = idMateria;
        this.calificacion = calificacion;
    }
}
