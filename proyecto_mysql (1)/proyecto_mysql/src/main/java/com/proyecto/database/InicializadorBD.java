package com.proyecto.database;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBD {

    /**
     * Inicializa la base de datos SQLite ejecutando schema_sqlite.sql.
     * Se puede llamar múltiples veces de forma segura (usa CREATE TABLE IF NOT EXISTS).
     */
    public static void inicializar() {
        try {
            Connection conn = ConexionSQLite.getInstance().getConexion();

            // Leer el schema específico para SQLite
            InputStream is = InicializadorBD.class.getResourceAsStream("/schema_sqlite.sql");

            if (is == null) {
                System.err.println("[SQLite] No se encontró schema_sqlite.sql en resources");
                return;
            }

            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            // Ejecutar sentencia por sentencia (SQLite no soporta múltiples en executeUpdate)
            for (String sentencia : sql.split(";")) {
                String trimmed = sentencia.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try (Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate(trimmed);
                    } catch (SQLException e) {
                        // Ignorar errores de duplicados en inserts iniciales
                        if (!e.getMessage().contains("UNIQUE constraint")) {
                            System.err.println("[SQLite] Error en: " + trimmed.substring(0, Math.min(60, trimmed.length())));
                            System.err.println("         " + e.getMessage());
                        }
                    }
                }
            }

            System.out.println("[SQLite] Base de datos inicializada correctamente.");

        } catch (Exception e) {
            System.err.println("[SQLite] Error al inicializar: " + e.getMessage());
            e.printStackTrace();
        }
    }
}