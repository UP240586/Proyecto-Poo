-- 1. Creación de la base de datos
CREATE DATABASE IF NOT EXISTS SistemaEscolar;
USE SistemaEscolar;

-- 2. Eliminación de tablas en orden por dependencias (opcional para pruebas)
DROP TABLE IF EXISTS Inscripcion;
DROP TABLE IF EXISTS Alumno;
DROP TABLE IF EXISTS Materia;

-- 3. Tabla: Alumno
CREATE TABLE Alumno (
    id_alumno INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    matricula VARCHAR(20) UNIQUE NOT NULL,
    edad INT NULL,
    tipo TINYINT NOT NULL DEFAULT 1,
    promedio_minimo DECIMAL(5,2) NULL,
    materias_reprobadas INT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Tabla: Materia
CREATE TABLE Materia (
    id_materia INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    creditos INT NOT NULL,
    tipo TINYINT NOT NULL DEFAULT 1,
    semestre INT NULL,
    area_club VARCHAR(100) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Tabla: Inscripcion (Relación Muchos a Muchos entre Alumno y Materia)
CREATE TABLE Inscripcion (
    id_inscripcion INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno INT NOT NULL,
    id_materia INT NOT NULL,
    fecha_inscripcion DATETIME DEFAULT CURRENT_TIMESTAMP,
    -- [CAMBIO] DECIMAL(4,2) solo llega a 99.99 y no permitia guardar 100.00
    calificacion DECIMAL(5,2),
    -- [CAMBIO] columnas para guardar el tipo de inscripcion (1 = Ordinaria, 2 = Remota)
    tipo TINYINT NOT NULL DEFAULT 1,
    periodo_escolar VARCHAR(20) NULL,
    plataforma_virtual VARCHAR(50) NULL,
    FOREIGN KEY (id_alumno) REFERENCES Alumno(id_alumno) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (id_materia) REFERENCES Materia(id_materia) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- DATOS DE PRUEBA

INSERT INTO Alumno (nombre, matricula ) VALUES
('Juan', 'ALU1001'),
('María', 'ALU1002');

INSERT INTO Materia (nombre, creditos) VALUES
('Programación Orientada a Objetos', 8),
('Bases de Datos', 8);

INSERT INTO Inscripcion (id_alumno, id_materia, calificacion) VALUES
(1, 1, 95.50),
(1, 2, 88.00),
(2, 1, 100.00);