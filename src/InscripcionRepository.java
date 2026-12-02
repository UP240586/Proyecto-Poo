import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

// PATRON REPOSITORY: lee y escribe inscripciones en la tabla Inscripcion.
public class InscripcionRepository {

    // INSERT. Al terminar, la inscripcion recibe el id que genero la base de datos.
    void guardar(Inscripcion i) throws SQLException {
        String sql = "INSERT INTO Inscripcion (id_alumno, id_materia, calificacion, tipo, "
                   + "periodo_escolar, plataforma_virtual) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, i.idAlumno);
            ps.setInt(2, i.idMateria);
            ps.setDouble(3, i.calificacion);

            if (i instanceof InscripcionOrdinaria) {
                ps.setInt(4, 1);
                ps.setString(5, ((InscripcionOrdinaria) i).periodoEscolar);
                ps.setNull(6, Types.VARCHAR);
            } else if (i instanceof InscripcionRemota) {
                ps.setInt(4, 2);
                ps.setNull(5, Types.VARCHAR);
                ps.setString(6, ((InscripcionRemota) i).plataformaVirtual);
            } else {
                ps.setInt(4, 1);
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
            }

            ps.executeUpdate();

            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    i.id = llaves.getInt(1);
                }
            }
        }
    }

    // UPDATE de la calificacion de una inscripcion.
    void actualizarCalificacion(int idInscripcion, double calificacion) throws SQLException {
        String sql = "UPDATE Inscripcion SET calificacion = ? WHERE id_inscripcion = ?";

        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, calificacion);
            ps.setInt(2, idInscripcion);
            ps.executeUpdate();
        }
    }

    // SELECT de todas las inscripciones, en un arreglo.
    Inscripcion[] listar() throws SQLException {
        String sql = "SELECT * FROM Inscripcion ORDER BY id_inscripcion";

        try (Connection c = ConexionBD.obtener();
             Statement st = c.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = st.executeQuery(sql)) {

            rs.last();
            Inscripcion[] lista = new Inscripcion[rs.getRow()];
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
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Inscripcion")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // La Factory elige la subclase segun la columna tipo.
    private Inscripcion leer(ResultSet rs) throws SQLException {
        return InscripcionFactory.crear(
                rs.getInt("tipo"),
                rs.getInt("id_inscripcion"),
                rs.getInt("id_alumno"),
                rs.getInt("id_materia"),
                rs.getDouble("calificacion"),         // NULL se lee como 0
                rs.getString("periodo_escolar"),
                rs.getString("plataforma_virtual"));
    }
}
