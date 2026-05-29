package com.proyecto.database;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionSQLite {

    private static ConexionSQLite instancia;
    private Connection conexion;

    private ConexionSQLite() throws SQLException {
        try {
            // Busca sistema_juego.db en el directorio raíz del proyecto
            Path base = Paths.get(System.getProperty("user.dir"));
            //System.out.println("dayana"+System.getProperty("user.dir"));
            Path dbPath = base.resolve("sistema_juego.db");

            // Si no está ahí, intenta un nivel arriba (cuando se ejecuta desde target/)
            if (!dbPath.toFile().exists() && base.getParent() != null) {
                dbPath = base.getParent().resolve("sistema_juego.db");
            }

            String url = "jdbc:sqlite:" + dbPath.toAbsolutePath();
            System.out.println("[SQLite] Conectando a: " + url);
            this.conexion = DriverManager.getConnection(url);
            System.out.println("[SQLite] Conexion OK");
        } catch (Exception e) {
            throw new SQLException("Error al conectar SQLite: " + e.getMessage(), e);
        }
    }

    public static ConexionSQLite getInstance() throws SQLException {
        if (instancia == null || instancia.conexion.isClosed()) {
            instancia = new ConexionSQLite();
        }
        return instancia;
    }

    public Connection getConexion() {
        return conexion;
    }

    public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
