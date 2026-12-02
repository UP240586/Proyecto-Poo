import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

// PATRON REPOSITORY: lee y escribe alumnos en la tabla Alumno.
// Es el unico lugar que conoce el SQL de los alumnos.
public class AlumnoRepository {

    // INSERT. Al terminar, el alumno recibe el id que genero la base de datos.
    void guardar(Alumno a) throws SQLException {
        String sql = "INSERT INTO Alumno (nombre, matricula, edad, tipo, promedio_minimo, materias_reprobadas) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, a.nombre);
            ps.setString(2, a.matricula);
            ps.setInt(3, a.edad);

            // tipo y dato extra segun la subclase
            if (a instanceof AlumnoRegular) {
                ps.setInt(4, 1);
                ps.setDouble(5, ((AlumnoRegular) a).promedioMinimo);
                ps.setNull(6, Types.INTEGER);
            } else if (a instanceof AlumnoIrregular) {
                ps.setInt(4, 2);
                ps.setNull(5, Types.DECIMAL);
                ps.setInt(6, ((AlumnoIrregular) a).materiasReprobadas);
            } else {
                ps.setInt(4, 1);
                ps.setNull(5, Types.DECIMAL);
                ps.setNull(6, Types.INTEGER);
            }

            ps.executeUpdate();

            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    a.id = llaves.getInt(1);
                }
            }
        }
    }

    // SELECT por id. Regresa null si no existe.
    Alumno buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Alumno WHERE id_alumno = ?";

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

    // SELECT de todos los alumnos, en un arreglo.
    Alumno[] listar() throws SQLException {
        String sql = "SELECT * FROM Alumno ORDER BY id_alumno";

        try (Connection c = ConexionBD.obtener();
             Statement st = c.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = st.executeQuery(sql)) {

            rs.last();
            Alumno[] lista = new Alumno[rs.getRow()]; // getRow() = numero de filas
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
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Alumno")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // Convierte una fila de la tabla en un objeto; la Factory elige la subclase segun la columna tipo.
    private Alumno leer(ResultSet rs) throws SQLException {
        return AlumnoFactory.crear(
                rs.getInt("tipo"),
                rs.getInt("id_alumno"),
                rs.getString("nombre"),
                rs.getInt("edad"),                    // NULL se lee como 0
                rs.getString("matricula"),
                rs.getDouble("promedio_minimo"),      // NULL se lee como 0
                rs.getInt("materias_reprobadas"));    // NULL se lee como 0
    }
}
