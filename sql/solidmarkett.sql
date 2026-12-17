CREATE DATABASE IF NOT EXISTS solidmarkett
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE solidmarkett;

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(60) NOT NULL,
    telefono   VARCHAR(16) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS pedido (
    codigo        CHAR(7) PRIMARY KEY,
    id_cliente    INT NOT NULL,
    tipo          ENUM('PERSONALIZADAS', 'RUNNING', 'URBANAS') NOT NULL,
    fecha_entrega DATE NOT NULL,
    estado        ENUM('RECIBIDO', 'EN_PRODUCCION', 'LISTO_PARA_RETIRO', 'ENTREGADO') NOT NULL,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS pedido_personalizadas (
    codigo     CHAR(7) PRIMARY KEY,
    pares      INT NOT NULL CHECK (pares BETWEEN 1 AND 30),
    con_diseno BOOLEAN NOT NULL,
    CONSTRAINT fk_personalizadas_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS pedido_running (
    codigo        CHAR(7) PRIMARY KEY,
    pares         INT NOT NULL CHECK (pares BETWEEN 1 AND 30),
    amortiguacion ENUM('BAJA', 'MEDIA', 'ALTA') NOT NULL,
    CONSTRAINT fk_running_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS pedido_urbanas (
    codigo CHAR(7) PRIMARY KEY,
    pares  INT NOT NULL CHECK (pares BETWEEN 1 AND 30),
    modelo ENUM('CLASICO', 'SKATE', 'TREKKING') NOT NULL,
    CONSTRAINT fk_urbanas_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE
) ENGINE = InnoDB;
