-- Esquema de guardado para un RPG (SQLite)

-- Una "partida" = un slot de guardado. Aquí va en qué parte de la historia vas.
CREATE TABLE IF NOT EXISTS partida (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre          TEXT    NOT NULL,
    capitulo        INTEGER NOT NULL DEFAULT 1,
    mision          TEXT    NOT NULL DEFAULT 'inicio',
    ultimo_guardado TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Eventos de historia ya ocurridos ("hablo_con_el_rey", "jefe_1_derrotado"...)
CREATE TABLE IF NOT EXISTS evento (
    partida_id INTEGER NOT NULL REFERENCES partida(id) ON DELETE CASCADE,
    clave      TEXT    NOT NULL,
    PRIMARY KEY (partida_id, clave)
);

-- Personajes del grupo, con sus estadísticas actuales y máximas
CREATE TABLE IF NOT EXISTS personaje (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    partida_id  INTEGER NOT NULL REFERENCES partida(id) ON DELETE CASCADE,
    nombre      TEXT    NOT NULL,
    vida        INTEGER NOT NULL,
    vida_max    INTEGER NOT NULL,
    mana        INTEGER NOT NULL,
    mana_max    INTEGER NOT NULL,
    energia     INTEGER NOT NULL,
    energia_max INTEGER NOT NULL,
    CHECK (vida    BETWEEN 0 AND vida_max),
    CHECK (mana    BETWEEN 0 AND mana_max),
    CHECK (energia BETWEEN 0 AND energia_max)
);

-- Catálogo de objetos que existen en el juego
CREATE TABLE IF NOT EXISTS objeto (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre      TEXT NOT NULL UNIQUE,
    tipo        TEXT NOT NULL,          -- 'pocion', 'arma', 'armadura', 'clave'...
    descripcion TEXT
);

-- Mochila: qué objetos tiene cada personaje y cuántos
CREATE TABLE IF NOT EXISTS mochila (
    personaje_id INTEGER NOT NULL REFERENCES personaje(id) ON DELETE CASCADE,
    objeto_id    INTEGER NOT NULL REFERENCES objeto(id),
    cantidad     INTEGER NOT NULL CHECK (cantidad > 0),
    PRIMARY KEY (personaje_id, objeto_id)
);
