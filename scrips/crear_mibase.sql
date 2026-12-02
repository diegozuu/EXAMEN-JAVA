CREATE DATABASE IF NOT EXISTS mibase;
USE mibase;

-- 1. Tabla Cliente
CREATE TABLE cliente (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         rut VARCHAR(12) NOT NULL UNIQUE,
                         nombre_completo VARCHAR(120) NOT NULL,
                         telefono VARCHAR(9) NOT NULL,
                         correo VARCHAR(160) NOT NULL
);

-- 2. Tabla Póliza de Seguro
CREATE TABLE poliza_seguro (
                               id INT AUTO_INCREMENT PRIMARY KEY,
                               codigo VARCHAR(10) NOT NULL UNIQUE,
                               cliente_id INT NOT NULL,
                               tipo VARCHAR(20) NOT NULL,
                               descripcion_general VARCHAR(300) NOT NULL,
                               descripcion_detallada TEXT NOT NULL,
                               porcentaje_cobertura DOUBLE NOT NULL,
                               estado VARCHAR(20) NOT NULL,
                               tope_consultas_anuales INT NULL,
                               copago_fijo_consulta DOUBLE NULL,
                               cantidad_especialidades INT NULL,
                               incluye_urgencia_dental BOOLEAN NULL,
                               cobertura_internacional BOOLEAN NULL,
                               monto_reembolso_anual_uf INT NULL,
                               prima_mensual DOUBLE NOT NULL,
                               CONSTRAINT fk_poliza_cliente
                                   FOREIGN KEY (cliente_id) REFERENCES cliente(id)
                                       ON DELETE RESTRICT
                                       ON UPDATE CASCADE
);