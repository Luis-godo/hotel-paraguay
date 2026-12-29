-- Hotel Paraguay - script MySQL (opcional: Hibernate crea las tablas automáticamente)
CREATE DATABASE IF NOT EXISTS hotel_paraguay CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE hotel_paraguay;

CREATE TABLE IF NOT EXISTS clientes (
  id_cliente        INT AUTO_INCREMENT PRIMARY KEY,
  nombre_titular    VARCHAR(100) NOT NULL,
  nro_documento     VARCHAR(20)  NOT NULL UNIQUE,
  telefono_contacto VARCHAR(30),
  email             VARCHAR(100),
  fecha_registro    DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS habitaciones (
  nro_habitacion INT PRIMARY KEY,
  tipo           VARCHAR(30) NOT NULL,
  piso           INT NOT NULL
);

CREATE TABLE IF NOT EXISTS reservas (
  id_reserva            INT AUTO_INCREMENT PRIMARY KEY,
  id_cliente            INT NOT NULL,
  nro_habitacion        INT NOT NULL,
  tarifa_noche          DECIMAL(12,2) NOT NULL,
  incluye_almuerzo      BIT NOT NULL,
  incluye_lavanderia    BIT NOT NULL,
  incluye_bold          BIT NOT NULL,
  fecha_llegada         DATE NOT NULL,
  fecha_salida_prevista DATE NOT NULL,
  fecha_salida          DATE,
  cantidad_ocupantes    INT NOT NULL,
  importe_total         DECIMAL(12,2) NOT NULL,
  estado                VARCHAR(15) NOT NULL,
  CONSTRAINT fk_reserva_cliente    FOREIGN KEY (id_cliente)     REFERENCES clientes(id_cliente),
  CONSTRAINT fk_reserva_habitacion FOREIGN KEY (nro_habitacion) REFERENCES habitaciones(nro_habitacion)
);
-- Las 22 habitaciones (101-106, 201-206, 301-306, 401-404) se cargan solas al primer inicio.
