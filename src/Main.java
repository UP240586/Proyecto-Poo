import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // FACADE: Main solo conoce al servicio
        ServicioEscolar servicio = new ServicioEscolar();

        // COMMAND: cada opcion del menu es un objeto Comando (posicion = numero de opcion)
        Comando[] comandos = new Comando[6];
        comandos[1] = new ComandoRegistrarAlumno(servicio, sc);
        comandos[2] = new ComandoRegistrarMateria(servicio, sc);
        comandos[3] = new ComandoInscribir(servicio, sc);
        comandos[4] = new ComandoCalificar(servicio, sc);
        comandos[5] = new ComandoReporte(servicio, sc);

        int opcion;

        do {
            mostrarMenu();
            opcion = sc.nextInt();
            sc.nextLine(); // limpiamos el buffer del Scanner

            if (opcion >= 1 && opcion <= 5) {
                comandos[opcion].ejecutar();
            } else if (opcion == 0) {
                System.out.println("Saliendo del programa...");
            } else {
                System.out.println("Opcion no valida, intenta de nuevo.");
            }

        } while (opcion != 0);

        sc.close();
    }

    static void mostrarMenu() {
        System.out.println("\n===== SISTEMA ESCOLAR =====");
        System.out.println("1. Registrar alumno");
        System.out.println("2. Registrar materia");
        System.out.println("3. Inscribir alumno a materia");
        System.out.println("4. Poner calificacion");
        System.out.println("5. Ver reporte general");
        System.out.println("0. Salir");
        System.out.print("Elige una opcion: ");
    }
}
