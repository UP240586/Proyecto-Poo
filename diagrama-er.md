# Diagrama de Clases - Sistema Escolar

```mermaid
classDiagram
    direction TB

    class Alumno {
        +int id
        +String nombre
        +int edad
        +String matricula
        ---
        +Alumno(id: int, nombre: String, edad: int, matricula: String)
    }

    class AlumnoRegular {
        +double promedioMinimo
        ---
        +AlumnoRegular(id: int, nombre: String, edad: int, matricula: String, promedioMinimo: double)
    }

    class AlumnoIrregular {
        +int materiasReprobadas
        ---
        +AlumnoIrregular(id: int, nombre: String, edad: int, matricula: String, materiasReprobadas: int)
    }

    class Materia {
        +int id
        +String nombre
        +int creditos
        ---
        +Materia(id: int, nombre: String, creditos: int)
    }

    class MateriaObligatoria {
        +int semestreCorrespondiente
        ---
        +MateriaObligatoria(id: int, nombre: String, creditos: int, semestreCorrespondiente: int)
    }

    class MateriaOpcional {
        +String areaClub
        ---
        +MateriaOpcional(id: int, nombre: String, creditos: int, areaClub: String)
    }

    class Inscripcion {
        +int id
        +int idAlumno
        +int idMateria
        +double calificacion
        ---
        +Inscripcion(id: int, idAlumno: int, idMateria: int, calificacion: double)
    }

    class InscripcionOrdinaria {
        +String periodoEscolar
        ---
        +InscripcionOrdinaria(id: int, idAlumno: int, idMateria: int, calificacion: double, periodoEscolar: String)
    }

    class InscripcionRemota {
        +String plataformaVirtual
        ---
        +InscripcionRemota(id: int, idAlumno: int, idMateria: int, calificacion: double, plataformaVirtual: String)
    }

    %% Relaciones de Herencia (Desglose hacia abajo)
    Alumno <|-- AlumnoRegular
    Alumno <|-- AlumnoIrregular

    Materia <|-- MateriaObligatoria
    Materia <|-- MateriaOpcional

    Inscripcion <|-- InscripcionOrdinaria
    Inscripcion <|-- InscripcionRemota

    %% Relaciones entre entidades
    Alumno "1" -- "0..*" Inscripcion : usa
    Inscripcion "0..*" -- "1" Materia : usa
```


---

# Diagrama de Clases - Patrones de Diseño

```mermaid
classDiagram
    direction LR

    class Main {
        +main(args: String[])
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

    class ServicioEscolar {
        <<Facade>>
        +registrarAlumno() String
        +registrarMateria() String
        +inscribir() String
        +calificar(indice, calificacion) String
        +mostrarReporte()
    }

    class AlumnoRepository {
        <<Repository>>
        +guardar(a: Alumno)
        +buscarPorId(id: int) Alumno
        +listar() Alumno[]
        +contar() int
    }
    class MateriaRepository {
        <<Repository>>
        +guardar(m: Materia)
        +buscarPorId(id: int) Materia
        +listar() Materia[]
        +contar() int
    }
    class InscripcionRepository {
        <<Repository>>
        +guardar(i: Inscripcion)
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

    class AlumnoFactory {
        <<Factory>>
        +crear(tipo, id, nombre, edad, matricula, promedioMinimo, materiasReprobadas) Alumno
    }
    class MateriaFactory {
        <<Factory>>
        +crear(tipo, id, nombre, creditos, semestre, areaClub) Materia
    }
    class InscripcionFactory {
        <<Factory>>
        +crear(tipo, id, idAlumno, idMateria, calificacion, periodo, plataforma) Inscripcion
    }

    class Alumno
    class AlumnoRegular
    class AlumnoIrregular
    class Materia
    class MateriaObligatoria
    class MateriaOpcional
    class Inscripcion
    class InscripcionOrdinaria
    class InscripcionRemota

    %% Command: Main ejecuta comandos
    Main --> Comando : ejecuta
    Comando <|-- ComandoRegistrarAlumno
    Comando <|-- ComandoRegistrarMateria
    Comando <|-- ComandoInscribir
    Comando <|-- ComandoCalificar
    Comando <|-- ComandoReporte

    %% Facade: los comandos solo conocen al Servicio
    ComandoRegistrarAlumno --> ServicioEscolar
    ComandoRegistrarMateria --> ServicioEscolar
    ComandoInscribir --> ServicioEscolar
    ComandoCalificar --> ServicioEscolar
    ComandoReporte --> ServicioEscolar

    %% El Servicio coordina Repository y Factory
    ServicioEscolar --> AlumnoRepository : guarda y busca con
    ServicioEscolar --> MateriaRepository : guarda y busca con
    ServicioEscolar --> InscripcionRepository : guarda y busca con
    ServicioEscolar ..> AlumnoFactory : pide crear con
    ServicioEscolar ..> MateriaFactory : pide crear con
    ServicioEscolar ..> InscripcionFactory : pide crear con

    %% Repository: leen y escriben en MySQL a traves de ConexionBD
    AlumnoRepository ..> ConexionBD : abre conexion
    MateriaRepository ..> ConexionBD : abre conexion
    InscripcionRepository ..> ConexionBD : abre conexion
    ConexionBD --> MySQL : JDBC

    %% Repository y Factory: al leer filas, el Repository usa la Factory
    AlumnoRepository ..> AlumnoFactory : reconstruye con
    MateriaRepository ..> MateriaFactory : reconstruye con
    InscripcionRepository ..> InscripcionFactory : reconstruye con

    %% Factory: cada una crea las hijas de su entidad
    AlumnoFactory ..> AlumnoRegular : crea
    AlumnoFactory ..> AlumnoIrregular : crea
    MateriaFactory ..> MateriaObligatoria : crea
    MateriaFactory ..> MateriaOpcional : crea
    InscripcionFactory ..> InscripcionOrdinaria : crea
    InscripcionFactory ..> InscripcionRemota : crea

    %% Herencia
    Alumno <|-- AlumnoRegular
    Alumno <|-- AlumnoIrregular
    Materia <|-- MateriaObligatoria
    Materia <|-- MateriaOpcional
    Inscripcion <|-- InscripcionOrdinaria
    Inscripcion <|-- InscripcionRemota
```
