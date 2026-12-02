import java.util.Scanner;

// Opcion 5 del menu: ver reporte general
public class ComandoReporte extends Comando {
    private ServicioEscolar servicio;
    private Scanner sc;

    ComandoReporte(ServicioEscolar servicio, Scanner sc) {
        this.servicio = servicio;
        this.sc = sc;
    }

    void ejecutar() {
        servicio.mostrarReporte();

        System.out.println("\nPresiona Enter para volver al menu...");
        sc.nextLine();
    }
}
