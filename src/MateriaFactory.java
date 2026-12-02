// PATRON FACTORY: decide que tipo de Materia crear.
public class MateriaFactory {

    // tipo 1 = Obligatoria, tipo 2 = Opcional
    static Materia crear(int tipo, int id, String nombre, int creditos,
                         int semestreCorrespondiente, String areaClub) {
        if (tipo == 1) {
            return new MateriaObligatoria(id, nombre, creditos, semestreCorrespondiente);
        }
        if (tipo == 2) {
            return new MateriaOpcional(id, nombre, creditos, areaClub);
        }
        return null; // tipo no valido
    }
}
