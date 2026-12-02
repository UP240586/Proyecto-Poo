import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Conexion a la base de datos SistemaEscolar (script_bd.sql).
public class ConexionBD {

    // ======== CAMBIA ESTOS 3 DATOS SI TU MySQL ES DIFERENTE ========
    private static final String URL = "jdbc:mariadb://localhost:3306/SistemaEscolar";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";
    // ================================================================

    // Abre una conexion nueva. Quien la pida debe cerrarla (con try-with-resources).
    static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
