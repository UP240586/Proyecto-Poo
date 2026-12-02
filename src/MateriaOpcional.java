// Hija de Materia
public class MateriaOpcional extends Materia {
    String areaClub;

    MateriaOpcional(int id, String nombre, int creditos, String areaClub) {
        super(id, nombre, creditos);
        this.areaClub = areaClub;
    }
}
