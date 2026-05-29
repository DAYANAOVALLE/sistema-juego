package com.proyecto.service;

import com.proyecto.database.ConexionDB;

import java.sql.*;

/**
 * Gestiona autenticación y registro de usuarios.
 * MySQL = principal
 * MongoDB = respaldo/sincronización
 */
public class GestorUsuarios {

    private static GestorUsuarios instancia;

    private GestorUsuarios() {}

    public static GestorUsuarios getInstance() {

        if (instancia == null) {
            instancia = new GestorUsuarios();
        }

        return instancia;
    }

    // ═══════════════════════════════════════
    // REGISTRAR USUARIO
    // ═══════════════════════════════════════
    public boolean registrarUsuario(String nombre, String password, String rol) {

        String sql = "INSERT INTO usuarios (nombreUsuario, password, rol) VALUES (?, ?, ?)";

        try {

            Connection con = ConexionDB.getInstance().getConexion();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, nombre);
            ps.setString(2, password);
            ps.setString(3, rol);

            ps.executeUpdate();

            // 🔥 Guardar también en Mongo
            Usuario u = new Usuario(nombre, password, rol);

            GestorMongo mongo = new GestorMongo();
            mongo.guardarUsuario(u);

            System.out.println("✅ Usuario registrado en MySQL y MongoDB");

            return true;

        } catch (SQLIntegrityConstraintViolationException e) {

            System.out.println("⚠ El usuario ya existe");

            return false;

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }

    // ═══════════════════════════════════════
    // AUTENTICAR USUARIO
    // ═══════════════════════════════════════
    public Usuario autenticar(String nombre, String password) {

        // 1️⃣ BUSCAR EN MYSQL
        String sql = "SELECT nombreUsuario, password, rol " +
                "FROM usuarios " +
                "WHERE nombreUsuario = ? AND password = ?";

        try {

            Connection con = ConexionDB.getInstance().getConexion();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, nombre);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            // ✅ ENCONTRADO EN MYSQL
            if (rs.next()) {

                System.out.println("✅ Usuario autenticado desde MySQL");

                return new Usuario(
                        rs.getString("nombreUsuario"),
                        rs.getString("password"),
                        rs.getString("rol")
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        // 2️⃣ SI NO EXISTE → BUSCAR EN MONGO
        System.out.println("⚠ Usuario no encontrado en MySQL. Buscando en MongoDB...");

        GestorMongo mongo = new GestorMongo();

        Usuario usuarioMongo = mongo.autenticarMongo(nombre, password);

        // ✅ SI EXISTE EN MONGO
        if (usuarioMongo != null) {

            System.out.println("✅ Login exitoso desde MongoDB");

            // 🔥 RE-SINCRONIZAR EN MYSQL
            registrarUsuario(
                    usuarioMongo.getNombreUsuario(),
                    usuarioMongo.getPassword(),
                    usuarioMongo.getRol()
            );

            return usuarioMongo;
        }

        // ❌ NO EXISTE EN NINGUNA
        System.out.println("❌ Usuario no encontrado");

        return null;
    }

    // ═══════════════════════════════════════
    // SINCRONIZAR MYSQL → MONGO
    // ═══════════════════════════════════════
    public void sincronizarUsuariosMongo() {

        String sql = "SELECT nombreUsuario, password, rol FROM usuarios";

        try {

            Connection con = ConexionDB.getInstance().getConexion();

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            GestorMongo mongo = new GestorMongo();

            while (rs.next()) {

                Usuario u = new Usuario(
                        rs.getString("nombreUsuario"),
                        rs.getString("password"),
                        rs.getString("rol")
                );

                mongo.guardarUsuario(u);
            }

            System.out.println("✅ Usuarios sincronizados a MongoDB");

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
}