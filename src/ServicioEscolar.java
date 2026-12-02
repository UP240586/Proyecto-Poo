import java.sql.SQLException;

// PATRON FACADE: la "ventanilla" del sistema.
// Los comandos solo hablan con esta clase; ella coordina los Repository (base de datos) y los Factory.
public class ServicioEscolar {
    private AlumnoRepository alumnos = new AlumnoRepository();
    private MateriaRepository materias = new MateriaRepository();
    private InscripcionRepository inscripciones = new InscripcionRepository();

    // ---------- Alta de Alumno ----------
    String registrarAlumno(int tipo, String nombre, int edad, String matricula,
                           double promedioMinimo, int materiasReprobadas) {
        Alumno a = AlumnoFactory.crear(tipo, 0, nombre, edad, matricula, promedioMinimo, materiasReprobadas);
        if (a == null) {
            return "Tipo de alumno no valido.";
        }
        try {
            alumnos.guardar(a);
            return "Alumno registrado con id " + a.id;
        } catch (SQLException e) {
            return errorBD(e);
        }
    }

    // ---------- Alta de Materia ----------
    String registrarMateria(int tipo, String nombre, int creditos,
                            int semestreCorrespondiente, String areaClub) {
        Materia m = MateriaFactory.crear(tipo, 0, nombre, creditos, semestreCorrespondiente, areaClub);
        if (m == null) {
            return "Tipo de materia no valido.";
        }
        try {
            materias.guardar(m);
            return "Materia registrada con id " + m.id;
        } catch (SQLException e) {
            return errorBD(e);
        }
    }

    // ---------- Inscripcion (relacion N:M) ----------
    // Regresa null si todo esta bien; si no, regresa el mensaje del problema.
    String validarInscripcion() {
        try {
            if (alumnos.contar() == 0 || materias.contar() == 0) {
                return "Necesitas al menos un alumno y una materia registrados.";
            }
            return null;
        } catch (SQLException e) {
            return errorBD(e);
        }
    }

    String inscribir(int idAlumno, int idMateria, int tipo, String periodoEscolar, String plataformaVirtual) {
        try {
            if (alumnos.buscarPorId(idAlumno) == null) {
                return "Ese id de alumno no existe.";
            }
            if (materias.buscarPorId(idMateria) == null) {
                return "Ese id de materia no existe.";
            }
            Inscripcion insc = InscripcionFactory.crear(tipo, 0, idAlumno, idMateria, 0.0,
                                                        periodoEscolar, plataformaVirtual);
            if (insc == null) {
                return "Tipo de inscripcion no valido.";
            }
            inscripciones.guardar(insc);
            return "Inscripcion registrada.";
        } catch (SQLException e) {
            return errorBD(e);
        }
    }

    // ---------- Calificacion ----------
    // Regresa null si se puede calificar; si no, regresa el mensaje del problema.
    String validarCalificacion() {
        try {
            if (inscripciones.contar() == 0) {
                return "Todavia no hay inscripciones.";
            }
            return null;
        } catch (SQLException e) {
            return errorBD(e);
        }
    }

    // "indice" es el numero que se ve en la lista de inscripciones (empieza en 0)
    String calificar(int indice, double calificacion) {
        try {
            Inscripcion[] lista = inscripciones.listar();
            if (indice < 0 || indice >= lista.length) {
                return "Ese numero no existe.";
            }
            inscripciones.actualizarCalificacion(lista[indice].id, calificacion);
            return "Calificacion actualizada.";
        } catch (SQLException e) {
            return errorBD(e);
        }
    }

    // ---------- Listados de apoyo ----------
    void mostrarAlumnos() {
        try {
            Alumno[] lista = alumnos.listar();
            System.out.println("--- Alumnos ---");
            for (int i = 0; i < lista.length; i++) {
                System.out.println(lista[i].id + ". " + lista[i].nombre);
            }
        } catch (SQLException e) {
            System.out.println(errorBD(e));
        }
    }

    void mostrarMaterias() {
        try {
            Materia[] lista = materias.listar();
            System.out.println("--- Materias ---");
            for (int i = 0; i < lista.length; i++) {
                System.out.println(lista[i].id + ". " + lista[i].nombre);
            }
        } catch (SQLException e) {
            System.out.println(errorBD(e));
        }
    }

    void mostrarInscripciones() {
        try {
            Inscripcion[] lista = inscripciones.listar();
            for (int i = 0; i < lista.length; i++) {
                Alumno a = alumnos.buscarPorId(lista[i].idAlumno);
                Materia m = materias.buscarPorId(lista[i].idMateria);
                System.out.println(i + ". " + a.nombre + " - " + m.nombre + " (calif. actual: " + lista[i].calificacion + ")");
            }
        } catch (SQLException e) {
            System.out.println(errorBD(e));
        }
    }

    // ---------- Reporte: recorre Alumno -> Inscripcion -> Materia ----------
    void mostrarReporte() {
        try {
            Alumno[] listaAlumnos = alumnos.listar();
            Inscripcion[] listaInscripciones = inscripciones.listar();

            System.out.println("\n===== REPORTE GENERAL =====");

            for (int i = 0; i < listaAlumnos.length; i++) {
                Alumno a = listaAlumnos[i];
                System.out.println("\nAlumno: " + a.nombre + " (matricula " + a.matricula + ")");
                System.out.println("Materias inscritas:");

                boolean tieneMaterias = false;

                for (int j = 0; j < listaInscripciones.length; j++) {
                    Inscripcion insc = listaInscripciones[j];
                    if (insc.idAlumno == a.id) {
                        tieneMaterias = true;
                        Materia m = materias.buscarPorId(insc.idMateria);
                        System.out.println("   - " + m.nombre + " (" + m.creditos + " creditos) - calif: " + insc.calificacion);
                    }
                }

                if (!tieneMaterias) {
                    System.out.println("   Sin materias inscritas.");
                }
            }
        } catch (SQLException e) {
            System.out.println(errorBD(e));
        }
    }

    // Mensaje cuando la base de datos falla (apagada, usuario incorrecto, etc.)
    private String errorBD(SQLException e) {
        return "Error de base de datos: " + e.getMessage();
    }
}
