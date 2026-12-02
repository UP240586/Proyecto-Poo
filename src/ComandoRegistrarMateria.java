import java.util.Scanner;

// Opcion 2 del menu: registrar materia
public class ComandoRegistrarMateria extends Comando {
    private ServicioEscolar servicio;
    private Scanner sc;

    ComandoRegistrarMateria(ServicioEscolar servicio, Scanner sc) {
        this.servicio = servicio;
        this.sc = sc;
    }

    void ejecutar() {
        System.out.print("Nombre de la materia: ");
        String nombre = sc.nextLine();

        System.out.print("Creditos: ");
        int creditos = sc.nextInt();
        sc.nextLine();

        System.out.print("Tipo de materia (1 = Obligatoria, 2 = Opcional): ");
        int tipo = sc.nextInt();
        sc.nextLine();

        int semestre = 0;
        String areaClub = "";

        if (tipo == 1) {
            System.out.print("Semestre correspondiente: ");
            semestre = sc.nextInt();
            sc.nextLine();
        } else if (tipo == 2) {
            System.out.print("Area o club: ");
            areaClub = sc.nextLine();
        }

        System.out.println(servicio.registrarMateria(tipo, nombre, creditos, semestre, areaClub));
    }
}
