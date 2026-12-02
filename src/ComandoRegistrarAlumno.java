import java.util.Scanner;

// Opcion 1 del menu: registrar alumno
public class ComandoRegistrarAlumno extends Comando {
    private ServicioEscolar servicio;
    private Scanner sc;

    ComandoRegistrarAlumno(ServicioEscolar servicio, Scanner sc) {
        this.servicio = servicio;
        this.sc = sc;
    }

    void ejecutar() {
        System.out.print("Nombre del alumno: ");
        String nombre = sc.nextLine();

        System.out.print("Edad: ");
        int edad = sc.nextInt();
        sc.nextLine();

        System.out.print("Matricula: ");
        String matricula = sc.nextLine();

        System.out.print("Tipo de alumno (1 = Regular, 2 = Irregular): ");
        int tipo = sc.nextInt();
        sc.nextLine();

        double promedioMinimo = 0;
        int materiasReprobadas = 0;

        if (tipo == 1) {
            System.out.print("Promedio minimo: ");
            promedioMinimo = sc.nextDouble();
            sc.nextLine();
        } else if (tipo == 2) {
            System.out.print("Materias reprobadas: ");
            materiasReprobadas = sc.nextInt();
            sc.nextLine();
        }

        System.out.println(servicio.registrarAlumno(tipo, nombre, edad, matricula, promedioMinimo, materiasReprobadas));
    }
}
