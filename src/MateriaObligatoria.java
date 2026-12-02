// Hija de Materia
public class MateriaObligatoria extends Materia {
    int semestreCorrespondiente;

    MateriaObligatoria(int id, String nombre, int creditos, int semestreCorrespondiente) {
        super(id, nombre, creditos);
        this.semestreCorrespondiente = semestreCorrespondiente;
    }
}
