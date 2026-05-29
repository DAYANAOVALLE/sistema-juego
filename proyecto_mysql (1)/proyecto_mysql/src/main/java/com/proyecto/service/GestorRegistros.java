package com.proyecto.service;

import com.proyecto.database.ConexionDB;
import com.proyecto.database.ConexionSQLite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestorRegistros {

    private static GestorRegistros instancia;
    private static final boolean USAR_SQLITE = true;

    private GestorRegistros() {}

    public static GestorRegistros getInstance() {
        if (instancia == null) {
            instancia = new GestorRegistros();
        }
        return instancia;
    }

    private Connection obtenerConexion() throws SQLException {
        if (USAR_SQLITE) {
            return ConexionSQLite.getInstance().getConexion();
        } else {
            return ConexionDB.getInstance().getConexion();
        }
    }

    // =========================
    // REGISTROS
    // =========================

    public int guardarRegistro(String nombreUsuario, Registro r) {

        String sql = """
    INSERT INTO registros
    (nombreUsuario, genero, edad, sentimiento, horasJuego, horasProductivas)
    VALUES (?,?,?,?,?,?)
    """;

        int generatedId = -1;

        try {

            // =========================
            // SQLITE
            // =========================
            Connection conSQLite = obtenerConexion();

            PreparedStatement psSQLite =
                    conSQLite.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                    );

            psSQLite.setString(1, nombreUsuario);
            psSQLite.setString(2, r.getGenero());
            psSQLite.setInt(3, r.getEdad());
            psSQLite.setDouble(4, r.getSentimiento());
            psSQLite.setInt(5, r.getHorasJuego());
            psSQLite.setInt(6, r.getHorasProductivas());

            psSQLite.executeUpdate();

            ResultSet keys =
                    psSQLite.getGeneratedKeys();

            if (keys.next()) {

                generatedId = keys.getInt(1);
            }

            // =========================
            // MONGO
            // =========================
            Registro registroConId =
                    new Registro(
                            generatedId,
                            r.getGenero(),
                            r.getEdad(),
                            r.getSentimiento(),
                            r.getHorasJuego(),
                            r.getHorasProductivas()
                    );

            new GestorMongo().guardarRegistroMongo(
                    nombreUsuario,
                    registroConId
            );

            System.out.println(
                    "✅ Registro guardado en SQLite + Mongo"
            );

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return generatedId;
    }
    public List<Registro> obtenerTodosLosRegistros() {

        List<Registro> lista = new ArrayList<>();

        String sql = """
            SELECT genero, edad, sentimiento, horasJuego, horasProductivas
            FROM registros
            ORDER BY fechaRegistro DESC
        """;

        try {
            Connection con = obtenerConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Registro(
                        rs.getString("genero"),
                        rs.getInt("edad"),
                        rs.getDouble("sentimiento"),
                        rs.getInt("horasJuego"),
                        rs.getInt("horasProductivas")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<Registro> obtenerRegistrosUsuario(String nombreUsuario) {

        List<Registro> lista = new ArrayList<>();

        String sql = """
            SELECT id, genero, edad, sentimiento, horasJuego, horasProductivas
            FROM registros
            WHERE nombreUsuario = ?
            ORDER BY fechaRegistro DESC
        """;

        try {
            Connection con = obtenerConexion();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, nombreUsuario);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Registro(
                        rs.getInt("id"),
                        rs.getString("genero"),
                        rs.getInt("edad"),
                        rs.getDouble("sentimiento"),
                        rs.getInt("horasJuego"),
                        rs.getInt("horasProductivas")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public boolean actualizarRegistro(int id, String nombreUsuario, Registro r) {

        try {

            // 🔥 Guardar versión antigua en historial Mongo
            Registro anterior =
                    obtenerRegistroPorId(id, nombreUsuario);

            if (anterior != null) {

                new GestorMongo()
                        .guardarHistorialRegistro(
                                nombreUsuario,
                                anterior
                        );
            }

            // =========================
            // ACTUALIZAR SQLITE
            // =========================
            String sql = """
        UPDATE registros
        SET genero = ?,
            edad = ?,
            sentimiento = ?,
            horasJuego = ?,
            horasProductivas = ?
        WHERE id = ? AND nombreUsuario = ?
        """;

            Connection sqlite = obtenerConexion();

            PreparedStatement psSQLite =
                    sqlite.prepareStatement(sql);

            psSQLite.setString(1, r.getGenero());
            psSQLite.setInt(2, r.getEdad());
            psSQLite.setDouble(3, r.getSentimiento());
            psSQLite.setInt(4, r.getHorasJuego());
            psSQLite.setInt(5, r.getHorasProductivas());
            psSQLite.setInt(6, id);
            psSQLite.setString(7, nombreUsuario);

            psSQLite.executeUpdate();

            // 🔥 ACTUALIZAR REGISTRO ACTUAL EN MONGO
            new GestorMongo().actualizarRegistroMongo(
                    id,
                    nombreUsuario,
                    r
            );

            System.out.println(
                    "✅ Registro actualizado en SQLite + Mongo"
            );

            return true;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    public Registro obtenerRegistroPorId(int id, String nombreUsuario) {

        String sql = """
            SELECT id, genero, edad, sentimiento, horasJuego, horasProductivas
            FROM registros
            WHERE id = ? AND nombreUsuario = ?
        """;

        try {
            Connection con = obtenerConexion();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);
            ps.setString(2, nombreUsuario);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Registro(
                        rs.getInt("id"),
                        rs.getString("genero"),
                        rs.getInt("edad"),
                        rs.getDouble("sentimiento"),
                        rs.getInt("horasJuego"),
                        rs.getInt("horasProductivas")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean eliminarRegistro(int id, String nombreUsuario) {

        try {
            Registro registro = obtenerRegistroPorId(id, nombreUsuario);

            if (registro == null) return false;

            new GestorMongo().guardarRegistroEliminado(nombreUsuario, registro);

            String sql = """
                DELETE FROM registros
                WHERE id = ? AND nombreUsuario = ?
            """;

            Connection con = obtenerConexion();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);
            ps.setString(2, nombreUsuario);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
    public void guardarJuegoBiblioteca(
            String usuario,
            Juego juego,
            String estado,
            String comentario
    ) {

        String sql = """
        INSERT INTO biblioteca_juegos
        (
            nombreUsuario,
            titulo,
            genero,
            plataforma,
            publisher,
            estadoEmocional,
            comentario
        )
        VALUES (?,?,?,?,?,?,?)
    """;

        try {

            // SQLITE
            Connection sqlite =
                    ConexionSQLite.getInstance().getConexion();

            PreparedStatement psSQLite =
                    sqlite.prepareStatement(sql);

            psSQLite.setString(1, usuario);
            psSQLite.setString(2, juego.getTitulo());
            psSQLite.setString(3, juego.getGenero());
            psSQLite.setString(4, juego.getPlataforma());
            psSQLite.setString(5, juego.getPublisher());
            psSQLite.setString(6, estado);
            psSQLite.setString(7, comentario);

            psSQLite.executeUpdate();

            // MYSQL
            Connection mysql =
                    ConexionDB.getInstance().getConexion();

            PreparedStatement psMySQL =
                    mysql.prepareStatement(sql);

            psMySQL.setString(1, usuario);
            psMySQL.setString(2, juego.getTitulo());
            psMySQL.setString(3, juego.getGenero());
            psMySQL.setString(4, juego.getPlataforma());
            psMySQL.setString(5, juego.getPublisher());
            psMySQL.setString(6, estado);
            psMySQL.setString(7, comentario);

            psMySQL.executeUpdate();

            System.out.println("✅ Juego guardado");

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
    public List<String[]> obtenerBiblioteca(String usuario) {

        List<String[]> lista = new ArrayList<>();

        String sql = """
        SELECT
            id,
            titulo,
            estadoEmocional,
            comentario
        FROM biblioteca_juegos
        WHERE nombreUsuario = ?
        ORDER BY fechaAgregado DESC
    """;

        try {

            Connection con = obtenerConexion();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, usuario);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                lista.add(new String[]{

                        rs.getString("id"),
                        rs.getString("titulo"),
                        rs.getString("estadoEmocional"),
                        rs.getString("comentario")
                });
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return lista;
    }
    public void eliminarJuegoBiblioteca(int id) {

        String sql = """
        SELECT * FROM biblioteca_juegos WHERE id = ?
    """;

        try {

            Connection con = obtenerConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                JuegoBiblioteca j = new JuegoBiblioteca(
                        rs.getInt("id"),
                        rs.getString("nombreUsuario"),
                        rs.getString("titulo"),
                        rs.getString("genero"),
                        rs.getString("plataforma"),
                        rs.getString("publisher"),
                        rs.getString("estadoEmocional"),
                        rs.getString("comentario")
                );

                // 🔥 guardar en Mongo antes de borrar
                new GestorMongo().guardarJuegoBibliotecaEliminado(
                        j.getNombreUsuario(),
                        j
                );
            }

            // luego borrar
            String delete = """
            DELETE FROM biblioteca_juegos WHERE id = ?
        """;

            PreparedStatement ps2 = con.prepareStatement(delete);
            ps2.setInt(1, id);
            ps2.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void actualizarEstadoJuego(
            int id,
            String estado
    ) {

        String selectSql = """
        SELECT *
        FROM biblioteca_juegos
        WHERE id = ?
    """;

        String updateSql = """
        UPDATE biblioteca_juegos
        SET estadoEmocional = ?
        WHERE id = ?
    """;

        try {

            // =========================
            // CONEXIONES
            // =========================
            Connection sqlite = ConexionSQLite.getInstance().getConexion();
            Connection mysql = ConexionDB.getInstance().getConexion();

            // =========================
            // 1. Obtener estado anterior (SQLite)
            // =========================
            PreparedStatement psSelect = sqlite.prepareStatement(selectSql);
            psSelect.setInt(1, id);

            ResultSet rs = psSelect.executeQuery();

            JuegoBiblioteca anterior = null;

            if (rs.next()) {

                anterior = new JuegoBiblioteca(
                        rs.getInt("id"),
                        rs.getString("nombreUsuario"),
                        rs.getString("titulo"),
                        rs.getString("genero"),
                        rs.getString("plataforma"),
                        rs.getString("publisher"),
                        rs.getString("estadoEmocional"),
                        rs.getString("comentario")
                );

                // =========================
                // 2. Guardar historial en Mongo
                // =========================
                new GestorMongo()
                        .guardarHistorialJuegoBiblioteca(
                                anterior.getNombreUsuario(),
                                anterior
                        );
            }

            // =========================
            // 3. UPDATE SQLITE
            // =========================
            PreparedStatement psSqlite = sqlite.prepareStatement(updateSql);
            psSqlite.setString(1, estado);
            psSqlite.setInt(2, id);

            int rowsSqlite = psSqlite.executeUpdate();

            // =========================
            // 4. UPDATE MYSQL
            // =========================
            PreparedStatement psMysql = mysql.prepareStatement(updateSql);
            psMysql.setString(1, estado);
            psMysql.setInt(2, id);

            int rowsMysql = psMysql.executeUpdate();

            // =========================
            // RESULTADO
            // =========================
            if (rowsSqlite > 0 || rowsMysql > 0) {
                System.out.println("🎮 Estado del juego actualizado en SQLite + MySQL + Mongo(historial)");
            } else {
                System.out.println("⚠ No se encontró el juego con ID: " + id);
            }

        } catch (SQLException e) {

            System.out.println("❌ Error actualizando estado del juego");
            e.printStackTrace();
        }
    }
    // =========================
    // ALERTAS
    // =========================

    public void guardarAlerta(
            int registroId,
            String tipo,
            String mensaje
    ) {

        String sql = """
        INSERT INTO alertas
        (registroId, tipo, mensaje)
        VALUES (?,?,?)
    """;

        try {

            // SQLITE
            Connection sqlite =
                    obtenerConexion();

            PreparedStatement psSQLite =
                    sqlite.prepareStatement(sql);

            psSQLite.setInt(1, registroId);
            psSQLite.setString(2, tipo);
            psSQLite.setString(3, mensaje);

            psSQLite.executeUpdate();

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
    // =========================
    // PROFESIONALES
    // =========================

    public List<String[]> obtenerProfesionales() {

        List<String[]> lista = new ArrayList<>();

        String sql = """
            SELECT nombre, especialidad, telefono, email, institucion
            FROM profesionales
        """;

        try {
            Connection con = obtenerConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new String[]{
                        rs.getString("nombre"),
                        rs.getString("especialidad"),
                        rs.getString("telefono"),
                        rs.getString("email"),
                        rs.getString("institucion")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =========================
    // EXPORTACIONES
    // =========================

    public void guardarExportacion(
            String nombreUsuario,
            String ruta,
            int total
    ) {

        String sql = """
        INSERT INTO exportaciones
        (nombreUsuario, rutaArchivo, totalRegistros)
        VALUES (?,?,?)
    """;

        try {

            // SQLITE
            Connection sqlite =
                    obtenerConexion();

            PreparedStatement psSQLite =
                    sqlite.prepareStatement(sql);

            psSQLite.setString(1, nombreUsuario);
            psSQLite.setString(2, ruta);
            psSQLite.setInt(3, total);

            psSQLite.executeUpdate();

            // MYSQL
            Connection mysql =
                    ConexionDB.getInstance().getConexion();

            PreparedStatement psMySQL =
                    mysql.prepareStatement(sql);

            psMySQL.setString(1, nombreUsuario);
            psMySQL.setString(2, ruta);
            psMySQL.setInt(3, total);

            psMySQL.executeUpdate();

            System.out.println(
                    "✅ Exportación guardada en SQLite + MySQL"
            );

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
    public void registrarCobroExportacion(
            String nombreUsuario,
            int totalRegistros
    ) {

        double costo = totalRegistros * 0.002;

        String sql = """
        INSERT INTO cobros_exportacion
        (nombreUsuario, monto, totalRegistros, descripcion)
        VALUES (?,?,?,?)
    """;

        try {

            // SQLITE
            Connection sqlite =
                    obtenerConexion();

            PreparedStatement psSQLite =
                    sqlite.prepareStatement(sql);

            psSQLite.setString(1, nombreUsuario);
            psSQLite.setDouble(2, costo);
            psSQLite.setInt(3, totalRegistros);
            psSQLite.setString(
                    4,
                    "Exportación CSV académica"
            );

            psSQLite.executeUpdate();

            // MYSQL
            Connection mysql =
                    ConexionDB.getInstance().getConexion();

            PreparedStatement psMySQL =
                    mysql.prepareStatement(sql);

            psMySQL.setString(1, nombreUsuario);
            psMySQL.setDouble(2, costo);
            psMySQL.setInt(3, totalRegistros);
            psMySQL.setString(
                    4,
                    "Exportación CSV académica"
            );

            psMySQL.executeUpdate();

            // MONGO
            new GestorMongo()
                    .guardarExportacionMongo(
                            nombreUsuario,
                            totalRegistros,
                            costo
                    );

            System.out.println(
                    "💰 Cobro guardado en SQLite + MySQL + Mongo"
            );

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }

    // =========================
    // SESIONES
    // =========================

    public int abrirSesion(String nombreUsuario, String rol) {

        String sql = """
        INSERT INTO sesiones (nombreUsuario, rol)
        VALUES (?,?)
    """;

        int idSesion = -1;

        try {

            // =========================
            // SQLITE
            // =========================
            Connection sqlite = ConexionSQLite.getInstance().getConexion();

            PreparedStatement psSQLite =
                    sqlite.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            psSQLite.setString(1, nombreUsuario);
            psSQLite.setString(2, rol);

            psSQLite.executeUpdate();

            ResultSet rs = psSQLite.getGeneratedKeys();

            if (rs.next()) {
                idSesion = rs.getInt(1);
            }

            // =========================
            // MYSQL
            // =========================
            Connection mysql = ConexionDB.getInstance().getConexion();

            PreparedStatement psMySQL =
                    mysql.prepareStatement(sql);

            psMySQL.setString(1, nombreUsuario);
            psMySQL.setString(2, rol);

            psMySQL.executeUpdate();

            System.out.println("✅ Sesión guardada en SQLite + MySQL");

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return idSesion;
    }

    public void cerrarSesion(int sesionId, String nombreUsuario) {

        String sqlSQLite = """
        UPDATE sesiones
        SET fin = CURRENT_TIMESTAMP
        WHERE id = ?
    """;

        String sqlMySQL = """
        UPDATE sesiones
        SET fin = CURRENT_TIMESTAMP
        WHERE nombreUsuario = ?
        AND fin IS NULL
        ORDER BY id DESC
        LIMIT 1
    """;

        try {

            // SQLITE
            Connection sqlite =
                    ConexionSQLite.getInstance().getConexion();

            PreparedStatement psSQLite =
                    sqlite.prepareStatement(sqlSQLite);

            psSQLite.setInt(1, sesionId);

            psSQLite.executeUpdate();

            // MYSQL
            Connection mysql =
                    ConexionDB.getInstance().getConexion();

            PreparedStatement psMySQL =
                    mysql.prepareStatement(sqlMySQL);

            psMySQL.setString(1, nombreUsuario);

            psMySQL.executeUpdate();

            System.out.println(
                    "✅ Sesión cerrada en SQLite + MySQL"
            );

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
}