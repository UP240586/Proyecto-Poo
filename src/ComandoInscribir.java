import java.util.Scanner;

// Opcion 3 del menu: inscribir alumno a materia (relacion N:M)
public class ComandoInscribir extends Comando {
    private ServicioEscolar servicio;
    private Scanner sc;

    ComandoInscribir(ServicioEscolar servicio, Scanner sc) {
        this.servicio = servicio;
        this.sc = sc;
    }

    void ejecutar() {
        String problema = servicio.validarInscripcion();
        if (problema != null) {
            System.out.println(problema);
            return;
        }

        servicio.mostrarAlumnos();
        System.out.print("Id del alumno a inscribir: ");
        int idAlumno = sc.nextInt();

        servicio.mostrarMaterias();
        System.out.print("Id de la materia: ");
        int idMateria = sc.nextInt();
        sc.nextLine();

        System.out.print("Tipo de inscripcion (1 = Ordinaria, 2 = Remota): ");
        int tipo = sc.nextInt();
        sc.nextLine();

        String periodo = "";
        String plataforma = "";

        if (tipo == 1) {
            System.out.print("Periodo escolar: ");
            periodo = sc.nextLine();
        } else if (tipo == 2) {
            System.out.print("Plataforma virtual: ");
            plataforma = sc.nextLine();
        }

        System.out.println(servicio.inscribir(idAlumno, idMateria, tipo, periodo, plataforma));
    }
}
