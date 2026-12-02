import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

// PATRON REPOSITORY: lee y escribe materias en la tabla Materia.
public class MateriaRepository {

    // INSERT. Al terminar, la materia recibe el id que genero la base de datos.
    void guardar(Materia m) throws SQLException {
        String sql = "INSERT INTO Materia (nombre, creditos, tipo, semestre, area_club) VALUES (?, ?, ?, ?, ?)";

        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, m.nombre);
            ps.setInt(2, m.creditos);

            if (m instanceof MateriaObligatoria) {
                ps.setInt(3, 1);
                ps.setInt(4, ((MateriaObligatoria) m).semestreCorrespondiente);
                ps.setNull(5, Types.VARCHAR);
            } else if (m instanceof MateriaOpcional) {
                ps.setInt(3, 2);
                ps.setNull(4, Types.INTEGER);
                ps.setString(5, ((MateriaOpcional) m).areaClub);
            } else {
                ps.setInt(3, 1);
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.VARCHAR);
            }

            ps.executeUpdate();

            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    m.id = llaves.getInt(1);
                }
            }
        }
    }

    // SELECT por id. Regresa null si no existe.
    Materia buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Materia WHERE id_materia = ?";

        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leer(rs);
                }
                return null;
            }
        }
    }

    // SELECT de todas las materias, en un arreglo.
    Materia[] listar() throws SQLException {
        String sql = "SELECT * FROM Materia ORDER BY id_materia";

        try (Connection c = ConexionBD.obtener();
             Statement st = c.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = st.executeQuery(sql)) {

            rs.last();
            Materia[] lista = new Materia[rs.getRow()];
            rs.beforeFirst();

            int i = 0;
            while (rs.next()) {
                lista[i] = leer(rs);
                i++;
            }
            return lista;
        }
    }

    int contar() throws SQLException {
        try (Connection c = ConexionBD.obtener();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Materia")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // La Factory elige la subclase segun la columna tipo.
    private Materia leer(ResultSet rs) throws SQLException {
        return MateriaFactory.crear(
                rs.getInt("tipo"),
                rs.getInt("id_materia"),
                rs.getString("nombre"),
                rs.getInt("creditos"),
                rs.getInt("semestre"),        // NULL se lee como 0
                rs.getString("area_club"));
    }
}
