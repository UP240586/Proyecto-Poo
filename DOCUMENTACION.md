# Sistema Escolar - Documentación de la Tercera Evaluación

## 1. Descripción del proyecto

Programa de consola en Java para administrar alumnos, materias e inscripciones, **guardando todo en una base de datos MySQL** (`script_bd.sql`). Un alumno puede inscribirse a varias materias y una materia puede tener varios alumnos (relación N:M, que se resuelve con la tabla `Inscripcion`).

Funciones del menú (todas leen o escriben en la base de datos):

| Opción | Qué hace | Operación SQL |
|---|---|---|
| 1. Registrar alumno | Guarda un alumno nuevo | `INSERT` en `Alumno` |
| 2. Registrar materia | Guarda una materia nueva | `INSERT` en `Materia` |
| 3. Inscribir alumno a materia | Relaciona un alumno con una materia | `SELECT` + `INSERT` en `Inscripcion` |
| 4. Poner calificación | Cambia la calificación de una inscripción | `SELECT` + `UPDATE` en `Inscripcion` |
| 5. Ver reporte general | Muestra alumnos, sus materias y calificaciones | `SELECT` en las tres tablas |

El proyecto usa herencia (cada entidad tiene dos tipos), conexión a MySQL con JDBC y los patrones de diseño descritos abajo.

## 2. Patrones de diseño implementados

| Categoría | Patrón | Programas (archivos en `src`) | Dónde se aplica |
|---|---|---|---|
| Creacional | **Factory** | `AlumnoFactory`, `MateriaFactory`, `InscripcionFactory` | `ServicioEscolar` las usa al registrar; los repositorios las usan al convertir filas de la base de datos en objetos |
| Estructural | **Facade** | `ServicioEscolar` | Los comandos solo hablan con esta clase; ella coordina repositorios y fábricas |
| Comportamiento | **Command** | `Comando`, `ComandoRegistrarAlumno`, `ComandoRegistrarMateria`, `ComandoInscribir`, `ComandoCalificar`, `ComandoReporte` | `Main` guarda los comandos en un arreglo y ejecuta el que elija el usuario en el menú |
| Apoyo (acceso a datos) | **Repository** | `AlumnoRepository`, `MateriaRepository`, `InscripcionRepository` (con `ConexionBD`) | `ServicioEscolar` los usa para leer y escribir en MySQL |

Nota: Repository es un patrón de acceso a datos y no pertenece a las tres categorías clásicas (creacional, estructural, comportamiento). Se incluye como apoyo; las tres categorías las cubren Factory, Facade y Command.

### 2.1 Factory (Creacional)

**Qué hace:** crea objetos. Recibe un tipo y regresa el objeto correcto sin que quien lo pide conozca las clases concretas.

**Cómo aplica en el proyecto:** cada entidad tiene dos tipos. `AlumnoFactory.crear(tipo, ...)` regresa un `AlumnoRegular` (tipo 1) o un `AlumnoIrregular` (tipo 2); lo mismo con materias (Obligatoria / Opcional) e inscripciones (Ordinaria / Remota). Se usa en dos momentos: al registrar un dato nuevo y cuando el repositorio lee una fila de la base de datos, donde la columna `tipo` le dice a la fábrica qué subclase reconstruir.

```mermaid
classDiagram
    class ServicioEscolar
    class AlumnoRepository
    class AlumnoFactory {
        <<Factory>>
        +crear(tipo, id, nombre, edad, matricula, promedioMinimo, materiasReprobadas) Alumno
    }
    class Alumno
    class AlumnoRegular
    class AlumnoIrregular
    ServicioEscolar ..> AlumnoFactory : pide crear
    AlumnoRepository ..> AlumnoFactory : reconstruye filas
    AlumnoFactory ..> AlumnoRegular : crea si tipo = 1
    AlumnoFactory ..> AlumnoIrregular : crea si tipo = 2
    Alumno <|-- AlumnoRegular
    Alumno <|-- AlumnoIrregular
```

`MateriaFactory` (con `MateriaObligatoria` y `MateriaOpcional`) e `InscripcionFactory` (con `InscripcionOrdinaria` e `InscripcionRemota`) siguen la misma estructura.

### 2.2 Facade (Estructural)

**Qué hace:** ofrece una entrada simple a un conjunto de clases. Por fuera expone pocos métodos y por dentro coordina varias partes.

**Cómo aplica en el proyecto:** `ServicioEscolar` es la única puerta del sistema. Por ejemplo, `inscribir(...)` verifica que el alumno y la materia existan, pide la creación a la fábrica y guarda en el repositorio. Los comandos no conocen los repositorios ni las fábricas.

```mermaid
classDiagram
    class Comando
    class ServicioEscolar {
        <<Facade>>
        +registrarAlumno() String
        +registrarMateria() String
        +inscribir() String
        +calificar() String
        +mostrarReporte()
    }
    class AlumnoRepository
    class MateriaRepository
    class InscripcionRepository
    class AlumnoFactory
    class MateriaFactory
    class InscripcionFactory
    Comando --> ServicioEscolar
    ServicioEscolar --> AlumnoRepository
    ServicioEscolar --> MateriaRepository
    ServicioEscolar --> InscripcionRepository
    ServicioEscolar ..> AlumnoFactory
    ServicioEscolar ..> MateriaFactory
    ServicioEscolar ..> InscripcionFactory
```

### 2.3 Command (Comportamiento)

**Qué hace:** convierte cada acción en un objeto con un método `ejecutar()`. Todas las acciones se tratan igual.

**Cómo aplica en el proyecto:** cada opción del menú es un comando. `Main` guarda los comandos en un arreglo (la posición es el número de opción) y solo llama a `comandos[opcion].ejecutar()`. No hay un `switch` que crezca con cada opción; para agregar una opción basta con crear un comando nuevo.

```mermaid
classDiagram
    class Main {
        -Comando[] comandos
        +main(args)
    }
    class Comando {
        <<Command>>
        +ejecutar()*
    }
    class ComandoRegistrarAlumno
    class ComandoRegistrarMateria
    class ComandoInscribir
    class ComandoCalificar
    class ComandoReporte
    class ServicioEscolar
    Main --> Comando : ejecuta
    Comando <|-- ComandoRegistrarAlumno
    Comando <|-- ComandoRegistrarMateria
    Comando <|-- ComandoInscribir
    Comando <|-- ComandoCalificar
    Comando <|-- ComandoReporte
    ComandoRegistrarAlumno --> ServicioEscolar
    ComandoRegistrarMateria --> ServicioEscolar
    ComandoInscribir --> ServicioEscolar
    ComandoCalificar --> ServicioEscolar
    ComandoReporte --> ServicioEscolar
```

### 2.4 Repository (apoyo)

**Qué hace:** lee y escribe los datos de una entidad, escondiendo dónde y cómo se almacenan.

**Cómo aplica en el proyecto:** cada entidad tiene su repositorio y **solo él contiene el SQL** de su tabla. Antes guardaban en arreglos en memoria; ahora usan JDBC (`INSERT`, `SELECT`, `UPDATE`) a través de `ConexionBD`. Al cambiar de arreglos a MySQL no hubo que tocar los comandos ni el menú, solo los repositorios.

```mermaid
classDiagram
    class ServicioEscolar
    class AlumnoRepository {
        <<Repository>>
        +guardar(a)
        +buscarPorId(id) Alumno
        +listar() Alumno[]
        +contar() int
    }
    class MateriaRepository {
        <<Repository>>
        +guardar(m)
        +buscarPorId(id) Materia
        +listar() Materia[]
        +contar() int
    }
    class InscripcionRepository {
        <<Repository>>
        +guardar(i)
        +actualizarCalificacion(id, calificacion)
        +listar() Inscripcion[]
        +contar() int
    }
    class ConexionBD {
        +obtener() Connection
    }
    class MySQL {
        <<base de datos SistemaEscolar>>
    }
    ServicioEscolar --> AlumnoRepository
    ServicioEscolar --> MateriaRepository
    ServicioEscolar --> InscripcionRepository
    AlumnoRepository ..> ConexionBD
    MateriaRepository ..> ConexionBD
    InscripcionRepository ..> ConexionBD
    ConexionBD --> MySQL : JDBC
```

### 2.5 Diagrama general

El diagrama completo (todos los patrones y la herencia juntos) está en `diagrama-er.md`, sección "Diagrama de Clases - Patrones de Diseño".

Flujo general: `Main` → `Comando` → `ServicioEscolar` (Facade) → `Repository` (lee y escribe en MySQL) y `Factory` (crea los objetos).

## 3. Estructura del proyecto

```
SistemaEscolar/
├── src/         código fuente (.java)
├── bin/         archivos compilados (.class)
├── lib/         conector JDBC (mariadb-java-client-2.7.6.jar)
├── capturas/    capturas de pantalla del programa corriendo
├── diagrama-er.md
├── script_bd.sql    estructura y datos de prueba de la base de datos
├── README.md
└── DOCUMENTACION.md
```

## 4. Base de datos y conexión

**Base de datos:** `SistemaEscolar`, con tres tablas: `Alumno`, `Materia` e `Inscripcion` (esta última une a las otras dos con llaves foráneas).

**Conexión:** la clase `ConexionBD` guarda tres datos que se pueden cambiar si tu MySQL es diferente:

```java
private static final String URL = "jdbc:mariadb://localhost:3306/SistemaEscolar";
private static final String USUARIO = "root";
private static final String CONTRASENA = "";
```

Los repositorios abren una conexión por operación con `try-with-resources` (se cierra sola) y usan `PreparedStatement` con parámetros `?`, que evita errores de comillas y la inyección SQL.

**Cambios hechos a `script_bd.sql`** (están marcados con `[CAMBIO]` dentro del archivo). Son los mínimos para que la base de datos guarde lo que el programa ya pide:

| Cambio | Motivo |
|---|---|
| `Alumno`: columna nueva `edad` | El programa pide la edad del alumno |
| `Alumno.apellido`, `Alumno.email` y `Materia.clave` dejan de ser obligatorios | El programa no pide esos datos; con `NOT NULL` el `INSERT` fallaba |
| `Inscripcion.calificacion` pasó de `DECIMAL(4,2)` a `DECIMAL(5,2)` | Con `(4,2)` el máximo es 99.99 y el dato de prueba `100.00` hacía fallar el script |
| `Alumno`, `Materia` e `Inscripcion`: columnas `tipo` y las del dato propio de cada tipo | Guardar si es Regular/Irregular, Obligatoria/Opcional u Ordinaria/Remota, y su dato (`promedio_minimo`, `materias_reprobadas`, `semestre`, `area_club`, `periodo_escolar`, `plataforma_virtual`) |

Las columnas `apellido`, `email`, `clave` y `fecha_nacimiento` se conservan en las tablas, pero el programa no las usa, así que quedan vacías en los registros nuevos. Las columnas nuevas tienen valor por defecto, así que los datos de prueba originales cargan igual.

**Qué cambió en las clases:** nada visible para el usuario; el menú, las preguntas y los mensajes son los mismos. Solo `Inscripcion` tiene ahora un `id` interno (el de su fila en la tabla) para poder actualizar su calificación. Los ids de alumnos, materias e inscripciones los genera la base de datos, así que continúan después de los datos de prueba (el primer alumno nuevo es el 3).

## 5. Requerimientos de instalación

**Software necesario**

- JDK (Java Development Kit) 8 o superior.
- Visual Studio Code con la extensión **Extension Pack for Java** (de Microsoft). Opcional: **Code Runner**, ya configurada en `.vscode/settings.json`.
- Un servidor MySQL o MariaDB encendido (por ejemplo MySQL Community Server, o XAMPP / MariaDB) y una forma de ejecutar el script: MySQL Workbench, phpMyAdmin o la línea de comandos.
- Conector JDBC: ya viene en la carpeta `lib` (`mariadb-java-client-2.7.6.jar`, compatible con MySQL y MariaDB). No hay que instalar nada más.
- Sistema operativo: Windows, macOS o Linux.

**Pasos para dejarlo funcionando**

1. Verifica Java en la terminal: `java -version` y `javac -version`.
2. Enciende el servidor MySQL/MariaDB.
3. Ejecuta `script_bd.sql` para crear la base de datos con sus datos de prueba.
   - Con la línea de comandos: `mysql -u root -p < script_bd.sql`
   - Con MySQL Workbench: abre el archivo y presiona el rayo (Execute).
   - Con phpMyAdmin: pestaña *Importar* y elige el archivo.
4. Abre `src/ConexionBD.java` y revisa que `USUARIO` y `CONTRASENA` sean los de tu MySQL (por defecto `root` y vacía, como XAMPP).
5. Ejecuta el programa.

**Cómo ejecutarlo**

Opción A, desde VS Code: abrir la carpeta `SistemaEscolar` y presionar el botón Run que aparece sobre `main` en `Main.java`.

Opción B, desde la terminal, dentro de la carpeta del proyecto:

```
javac -cp "lib/*" -d bin src/*.java
java -cp "bin;lib/*" Main        (Windows)
java -cp "bin:lib/*" Main        (macOS / Linux)
```

**Problemas frecuentes** (el programa muestra `Error de base de datos:` seguido del mensaje del conector)

| Si el mensaje contiene... | Qué hacer |
|---|---|
| `Socket fail to connect` o `Connection refused` | Enciende el servidor MySQL (en XAMPP, botón Start de MySQL) y revisa el puerto de la `URL` en `ConexionBD.java` |
| `Access denied` | Corrige `USUARIO` y `CONTRASENA` en `ConexionBD.java` |
| `Unknown database` | Ejecuta `script_bd.sql` |
| `No suitable driver` | Verifica que el .jar esté en `lib` y que lo ejecutes con `-cp "bin;lib/*"` (o con el botón Run de VS Code) |

Si tu MySQL 8 rechaza el usuario aunque los datos sean correctos (problema de autenticación), usa el conector oficial: descarga *MySQL Connector/J* desde dev.mysql.com, copia su `.jar` a `lib`, **borra** `mariadb-java-client-2.7.6.jar` y cambia la `URL` de `ConexionBD.java` a `jdbc:mysql://localhost:3306/SistemaEscolar`.

## 6. Pantallas del proyecto corriendo

Antes de empezar, ejecuta `script_bd.sql` para dejar la base de datos con sus datos de prueba (2 alumnos, 2 materias y 3 inscripciones). Toma estas capturas en tu equipo y guárdalas en la carpeta `capturas/`.

**Captura 1: menú y registro de alumno** (`captura1_menu_y_registro.png`)

Ejecuta el programa y teclea: opción `1`, nombre `Ana Lopez`, edad `20`, matrícula `A001`, tipo `1`, promedio mínimo `8.5`. Debe verse el menú y, al final, `Alumno registrado con id 3`.

**Captura 2: inscripción** (`captura2_inscripcion.png`)

Opción `2`: nombre `Sistemas Operativos`, créditos `8`, tipo `1`, semestre `4` (debe decir `Materia registrada con id 3`). Después opción `3`: alumno `3`, materia `3`, tipo `1`, periodo `2025-A`. Deben verse las listas de alumnos y materias (los datos de prueba más los nuevos) y `Inscripcion registrada.`

**Captura 3: calificación y reporte general** (`captura3_reporte.png`)

Opción `4`: debe listar las inscripciones, la última es `3. Ana Lopez - Sistemas Operativos (calif. actual: 0.0)`. Escribe el número `3` y la calificación `92` (debe decir `Calificacion actualizada.`). Luego opción `5`. El reporte debe mostrar, al final:

```
Alumno: Ana Lopez (matricula A001)
Materias inscritas:
   - Sistemas Operativos (8 creditos) - calif: 92.0
```

Los alumnos de prueba aparecen solo con su nombre (`Juan`, `María`) porque el programa no usa el apellido.

**Captura 4 (recomendada): datos guardados en MySQL** (`captura4_base_de_datos.png`)

Es la prueba de que el programa guarda en la base de datos. En phpMyAdmin, MySQL Workbench o la línea de comandos ejecuta:

```sql
SELECT * FROM SistemaEscolar.Inscripcion;
```

Debe aparecer la inscripción 4 de Ana (alumno 3, materia 3) con calificación `92.00`.

## 7. Entrega

- Código: carpeta `src` (y `bin` con lo compilado), más `lib` con el conector.
- Base de datos: `script_bd.sql`.
- Documentación: este archivo (`DOCUMENTACION.md`), `diagrama-er.md` y `README.md`.
- Capturas: carpeta `capturas`.
