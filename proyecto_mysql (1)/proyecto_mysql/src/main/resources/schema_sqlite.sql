-- ============================================
--  SQLite schema - sistema_juego
--  (Compatible con SQLite: sin AUTO_INCREMENT,
--   sin ENUM, sin FOREIGN KEY enforcement)
-- ============================================

CREATE TABLE IF NOT EXISTS registros (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    nombreUsuario    TEXT    NOT NULL,
    genero           TEXT    NOT NULL,
    edad             INTEGER NOT NULL,
    sentimiento      REAL    NOT NULL,
    horasJuego       INTEGER NOT NULL,
    horasProductivas INTEGER NOT NULL,
    fechaRegistro    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS alertas (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    registroId  INTEGER NOT NULL,
    tipo        TEXT    NOT NULL,
    mensaje     TEXT    NOT NULL,
    fechaAlerta TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS profesionales (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre       TEXT NOT NULL,
    especialidad TEXT NOT NULL,
    telefono     TEXT,
    email        TEXT,
    institucion  TEXT
);

CREATE TABLE IF NOT EXISTS exportaciones (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    nombreUsuario    TEXT    NOT NULL,
    fechaExportacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    rutaArchivo      TEXT,
    totalRegistros   INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sesiones (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    nombreUsuario TEXT    NOT NULL,
    rol           TEXT    NOT NULL,
    inicio        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fin           TIMESTAMP
);
CREATE TABLE IF NOT EXISTS cobros_exportacion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombreUsuario TEXT NOT NULL,
    monto REAL NOT NULL,
    totalRegistros INTEGER NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    descripcion TEXT
);
CREATE TABLE IF NOT EXISTS biblioteca_juegos (

    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombreUsuario TEXT NOT NULL,
    titulo TEXT NOT NULL,
    genero TEXT,
    plataforma TEXT,
    publisher TEXT,
    estadoEmocional TEXT NOT NULL,
    comentario TEXT,
    fechaAgregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Datos iniciales de profesionales (INSERT OR IGNORE para no duplicar)
INSERT OR IGNORE INTO profesionales (id, nombre, especialidad, telefono, email, institucion) VALUES
    (1, 'Línea 106',          'Salud Mental General',      '106',            NULL,                        'Ministerio de Salud Colombia'),
    (2, 'Andrea Morales',     'Psicología clínica',        '(310) 555-0101', 'andreaps@correo.com',       NULL),
    (3, 'Carlos Ruiz',        'Terapia conductual',        '(320) 555-0202', 'carlosruiz@psi.co',         NULL),
    (4, 'Luisa Fernández',    'Adicciones digitales',      '(315) 555-0303', 'luisaf@saludmental.co',     NULL),
    (5, 'Hospital de Bosa',   'Centro de Adicciones',      '(601) 760-0212', NULL,                        'Hospital de Bosa'),
    (6, 'Clínica N.S. Paz',   'Salud Mental Hospitalaria', '(601) 236-5333', NULL,                        'Clínica Nuestra Señora de la Paz');
