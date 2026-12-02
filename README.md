## Sistema Escolar

Proyecto de Java (Alumno, Materia, Inscripcion) conectado a una base de datos MySQL, con herencia y 4 patrones de diseno: Factory (creacional), Facade (estructural), Command (comportamiento) y Repository (acceso a datos).

## Estructura de carpetas

- `src`: los archivos fuente (.java)
- `bin`: aqui se generan los archivos compilados (.class)
- `lib`: conector JDBC (`mariadb-java-client-2.7.6.jar`, sirve para MySQL y MariaDB)
- `capturas`: capturas de pantalla del programa corriendo
- `diagrama-er.md`: diagramas del proyecto (clases con herencia y clases de los patrones). Ctrl+Shift+V para verlos
- `DOCUMENTACION.md`: documentacion completa (patrones, diagramas, base de datos, requisitos de instalacion y pantallas)
- `script_bd.sql`: estructura y datos de prueba de la base de datos

## Requerimientos

- JDK 8 o superior
- VS Code con Extension Pack for Java
- Servidor MySQL o MariaDB encendido (ej. MySQL Community Server o XAMPP)

## Como dejarlo funcionando

1. Enciende MySQL.
2. Ejecuta `script_bd.sql` (Workbench, phpMyAdmin o `mysql -u root -p < script_bd.sql`).
3. Revisa usuario y contrasena en `src/ConexionBD.java` (por defecto `root` y vacia).
4. Abre la carpeta en VS Code y corre `Main.java` con el boton Run.

Desde la terminal, dentro de la carpeta del proyecto:

    javac -cp "lib/*" -d bin src/*.java
    java -cp "bin;lib/*" Main        (Windows)
    java -cp "bin:lib/*" Main        (macOS / Linux)
