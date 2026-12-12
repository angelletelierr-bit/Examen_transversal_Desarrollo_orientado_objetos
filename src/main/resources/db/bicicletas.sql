-- =====================================================================
-- Script de base de datos - Inventario de bicicletas (SQLite)
-- Se ejecuta automáticamente al iniciar la aplicación (ConexionBD)
-- y también se puede ejecutar a mano con: sqlite3 bicicletas.db < bicicletas.sql
-- =====================================================================

-- Catálogo de tipos: conserva el subtipo para reconstruir cada subclase en Java
CREATE TABLE IF NOT EXISTS tipo_bicicleta (
    id      INTEGER PRIMARY KEY,
    nombre  TEXT    NOT NULL UNIQUE
);

-- Tabla única de bicicletas: campos comunes + FK al tipo + campos específicos opcionales
CREATE TABLE IF NOT EXISTS bicicleta (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo         TEXT    NOT NULL UNIQUE,
    modelo         TEXT    NOT NULL,
    fecha_ingreso  TEXT    NOT NULL,
    id_tipo        INTEGER NOT NULL,
    marchas        INTEGER CHECK (marchas IS NULL OR marchas > 0),
    autonomia_km   INTEGER CHECK (autonomia_km IS NULL OR autonomia_km > 0),
    CONSTRAINT fk_bicicleta_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_bicicleta (id)
);

-- Datos del catálogo de tipos
INSERT OR IGNORE INTO tipo_bicicleta (id, nombre) VALUES (1, 'Convencional');
INSERT OR IGNORE INTO tipo_bicicleta (id, nombre) VALUES (2, 'Electrica');

-- Datos de ejemplo (solo se insertan si el código no existe)
INSERT OR IGNORE INTO bicicleta (codigo, modelo, fecha_ingreso, id_tipo, marchas, autonomia_km)
VALUES ('A-01', 'Trek Marlin 5', '2026-03-01', 1, 21, NULL);
INSERT OR IGNORE INTO bicicleta (codigo, modelo, fecha_ingreso, id_tipo, marchas, autonomia_km)
VALUES ('B-02', 'Specialized Turbo Vado', '2026-04-15', 2, NULL, 45);
INSERT OR IGNORE INTO bicicleta (codigo, modelo, fecha_ingreso, id_tipo, marchas, autonomia_km)
VALUES ('A-03', 'Oxford Mercury', '2026-05-20', 1, 6, NULL);
