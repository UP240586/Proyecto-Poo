import java.util.Scanner;

// Opcion 4 del menu: poner calificacion
public class ComandoCalificar extends Comando {
    private ServicioEscolar servicio;
    private Scanner sc;

    ComandoCalificar(ServicioEscolar servicio, Scanner sc) {
        this.servicio = servicio;
        this.sc = sc;
    }

    void ejecutar() {
        String problema = servicio.validarCalificacion();
        if (problema != null) {
            System.out.println(problema);
            return;
        }

        servicio.mostrarInscripciones();

        System.out.print("Numero de inscripcion a calificar: ");
        int indice = sc.nextInt();

        System.out.print("Nueva calificacion: ");
        double calif = sc.nextDouble();
        sc.nextLine();

        System.out.println(servicio.calificar(indice, calif));
    }
}
