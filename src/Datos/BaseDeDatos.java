package Datos;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Toda la comunicación entre el juego y la base de datos pasa por aquí.
 * El resto del juego nunca escribe SQL: solo llama a estos métodos.
 */
public class BaseDeDatos implements AutoCloseable {

    // ---- Datos que el juego maneja (Java 16+) ----
    public record Personaje(long id, String nombre,
                            int vida, int vidaMax,
                            int mana, int manaMax,
                            int energia, int energiaMax) {}

    public record ItemMochila(long objetoId, String nombre, String tipo, int cantidad) {}

    public record Progreso(int capitulo, String mision, String ultimoGuardado) {}

    private final Connection conn;

    public BaseDeDatos(String archivo) throws SQLException {
        conn = DriverManager.getConnection("jdbc:sqlite:" + archivo);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); // SQLite las trae apagadas por defecto
        }
    }

    /** Ejecuta schema.sql (las tablas usan IF NOT EXISTS, así que es seguro llamarlo siempre). */
    public void crearTablas(Path schema) throws Exception {
        String sql = Files.readString(schema);
        try (Statement st = conn.createStatement()) {
            for (String sentencia : sql.split(";")) {
                if (!sentencia.isBlank()) st.execute(sentencia);
            }
        }
    }

    // =================== PARTIDA / HISTORIA ===================

    public long nuevaPartida(String nombre) throws SQLException {
        String sql = "INSERT INTO partida(nombre) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public void guardarProgreso(long partidaId, int capitulo, String mision) throws SQLException {
        String sql = "UPDATE partida SET capitulo = ?, mision = ?, ultimo_guardado = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, capitulo);
            ps.setString(2, mision);
            ps.setLong(3, partidaId);
            ps.executeUpdate();
        }
    }

    public Progreso cargarProgreso(long partidaId) throws SQLException {
        String sql = "SELECT capitulo, mision, ultimo_guardado FROM partida WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, partidaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Progreso(rs.getInt(1), rs.getString(2), rs.getString(3));
            }
        }
    }

    public void marcarEvento(long partidaId, String clave) throws SQLException {
        String sql = "INSERT OR IGNORE INTO evento(partida_id, clave) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, partidaId);
            ps.setString(2, clave);
            ps.executeUpdate();
        }
    }

    public boolean eventoOcurrido(long partidaId, String clave) throws SQLException {
        String sql = "SELECT 1 FROM evento WHERE partida_id = ? AND clave = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, partidaId);
            ps.setString(2, clave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // =================== PERSONAJES ===================

    /** Crea un personaje con vida, maná y energía al máximo. */
    public long crearPersonaje(long partidaId, String nombre, int vidaMax, int manaMax, int energiaMax)
            throws SQLException {
        String sql = """
                INSERT INTO personaje(partida_id, nombre, vida, vida_max, mana, mana_max, energia, energia_max)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, partidaId);
            ps.setString(2, nombre);
            ps.setInt(3, vidaMax);   ps.setInt(4, vidaMax);
            ps.setInt(5, manaMax);   ps.setInt(6, manaMax);
            ps.setInt(7, energiaMax); ps.setInt(8, energiaMax);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public void actualizarStats(Personaje p) throws SQLException {
        String sql = """
                UPDATE personaje SET vida = ?, vida_max = ?, mana = ?, mana_max = ?,
                                     energia = ?, energia_max = ?
                WHERE id = ?""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.vida());    ps.setInt(2, p.vidaMax());
            ps.setInt(3, p.mana());    ps.setInt(4, p.manaMax());
            ps.setInt(5, p.energia()); ps.setInt(6, p.energiaMax());
            ps.setLong(7, p.id());
            ps.executeUpdate();
        }
    }

    public List<Personaje> personajesDePartida(long partidaId) throws SQLException {
        String sql = "SELECT * FROM personaje WHERE partida_id = ? ORDER BY id";
        List<Personaje> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, partidaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Personaje(
                            rs.getLong("id"), rs.getString("nombre"),
                            rs.getInt("vida"), rs.getInt("vida_max"),
                            rs.getInt("mana"), rs.getInt("mana_max"),
                            rs.getInt("energia"), rs.getInt("energia_max")));
                }
            }
        }
        return lista;
    }

    // =================== OBJETOS Y MOCHILA ===================

    /** Registra un objeto en el catálogo (si ya existe, devuelve su id). */
    public long registrarObjeto(String nombre, String tipo, String descripcion) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO objeto(nombre, tipo, descripcion) VALUES (?, ?, ?)")) {
            ps.setString(1, nombre);
            ps.setString(2, tipo);
            ps.setString(3, descripcion);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM objeto WHERE nombre = ?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    /** Mete objetos en la mochila; si ya tenía de ese objeto, suma la cantidad. */
    public void agregarObjeto(long personajeId, long objetoId, int cantidad) throws SQLException {
        String sql = """
                INSERT INTO mochila(personaje_id, objeto_id, cantidad) VALUES (?, ?, ?)
                ON CONFLICT(personaje_id, objeto_id) DO UPDATE SET cantidad = cantidad + excluded.cantidad""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, personajeId);
            ps.setLong(2, objetoId);
            ps.setInt(3, cantidad);
            ps.executeUpdate();
        }
    }

    /** Saca objetos de la mochila. Devuelve false si no tenía suficientes. */
    public boolean quitarObjeto(long personajeId, long objetoId, int cantidad) throws SQLException {
        // Si se usan todos, se borra la fila
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM mochila WHERE personaje_id = ? AND objeto_id = ? AND cantidad = ?")) {
            ps.setLong(1, personajeId);
            ps.setLong(2, objetoId);
            ps.setInt(3, cantidad);
            if (ps.executeUpdate() == 1) return true;
        }
        // Si sobran, se resta
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE mochila SET cantidad = cantidad - ? WHERE personaje_id = ? AND objeto_id = ? AND cantidad > ?")) {
            ps.setInt(1, cantidad);
            ps.setLong(2, personajeId);
            ps.setLong(3, objetoId);
            ps.setInt(4, cantidad);
            return ps.executeUpdate() == 1;
        }
    }

    public List<ItemMochila> verMochila(long personajeId) throws SQLException {
        String sql = """
                SELECT o.id, o.nombre, o.tipo, m.cantidad
                FROM mochila m JOIN objeto o ON o.id = m.objeto_id
                WHERE m.personaje_id = ?
                ORDER BY o.tipo, o.nombre""";
        List<ItemMochila> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, personajeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ItemMochila(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getInt(4)));
                }
            }
        }
        return lista;
    }

    // =================== GUARDADO COMPLETO ===================

    /**
     * Guarda progreso + stats de todo el grupo en una sola transacción:
     * o se guarda todo, o no se guarda nada (evita partidas corruptas).
     */
    public void guardarTodo(long partidaId, int capitulo, String mision, List<Personaje> grupo)
            throws SQLException {
        conn.setAutoCommit(false);
        try {
            guardarProgreso(partidaId, capitulo, mision);
            for (Personaje p : grupo) actualizarStats(p);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public void close() throws SQLException {
        conn.close();
    }
}
