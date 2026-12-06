CREATE DATABASE IF NOT EXISTS servitec_express
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE servitec_express;

-- Tabla padre: Cliente (C4)
CREATE TABLE cliente (
                         rut VARCHAR(12) NOT NULL,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono CHAR(9) NOT NULL,
                         correo VARCHAR(100) NOT NULL,
                         PRIMARY KEY (rut)
);

-- Tabla hija: Equipo (C1, C2, C5, C6) con relación 1:N hacia Cliente
CREATE TABLE equipo (
                        codigo CHAR(7) NOT NULL,
                        tipo_equipo ENUM('Notebook', 'PC de escritorio', 'All-in-One') NOT NULL,
                        marca VARCHAR(50) NOT NULL,
                        modelo VARCHAR(50) NOT NULL,
                        descripcion_problema VARCHAR(255) NOT NULL,
                        estado ENUM('Recibido', 'Presupuestado', 'En reparación', 'Retirado') NOT NULL DEFAULT 'Recibido',
    -- Atributos propios de Notebook
                        tipo_falla VARCHAR(30) NULL,
                        horas_bateria INT NULL,
    -- Atributos propios de PC de escritorio
                        tipo_gabinete VARCHAR(30) NULL,
                        tipo_gpu VARCHAR(30) NULL,
    -- Atributos propios de All-in-One
                        sistema_operativo VARCHAR(30) NULL,
                        tipo_almacenamiento VARCHAR(20) NULL,
    -- Clave foránea hacia cliente
                        rut_cliente VARCHAR(12) NOT NULL,
                        CONSTRAINT chk_horas_bateria CHECK (horas_bateria IS NULL OR horas_bateria BETWEEN 2 AND 15),
                        PRIMARY KEY (codigo),
                        CONSTRAINT fk_equipo_cliente
                            FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
                                ON UPDATE CASCADE
                                ON DELETE RESTRICT
);

-- Datos iniciales de prueba para verificar carga en TableView
INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES
                                                                 ('21345678-4', 'Camila Rojas Fuentes', '987654321', 'camila.rojas@example.cl'),
                                                                 ('20987654-K', 'Matías Pérez Soto', '912345678', 'matias.perez@example.cl');

INSERT INTO equipo (codigo, tipo_equipo, marca, modelo, descripcion_problema, estado, tipo_falla, horas_bateria, tipo_gabinete, tipo_gpu, sistema_operativo, tipo_almacenamiento, rut_cliente) VALUES
                                                                                                                                                                                                   ('ABC1234', 'Notebook', 'Lenovo', 'IdeaPad Gaming 3', 'Pantalla trizada tras caída', 'Recibido', 'pantalla', 6, NULL, NULL, NULL, NULL, '21345678-4'),
                                                                                                                                                                                                   ('XYZ5678', 'PC de escritorio', 'ASUS', 'Custom Tower', 'Sobrecalentamiento al jugar', 'Presupuestado', NULL, NULL, 'torre', 'dedicada', NULL, NULL, '20987654-K'),
                                                                                                                                                                                                   ('AIO2026', 'All-in-One', 'HP', 'Pavilion 24', 'Inicio lento del sistema', 'En reparación', NULL, NULL, NULL, NULL, 'Windows', 'SSD', '21345678-4');