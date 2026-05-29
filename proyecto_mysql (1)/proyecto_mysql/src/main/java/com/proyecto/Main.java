package com.proyecto;

import com.proyecto.database.ConexionMongo;
import com.proyecto.database.InicializadorBD;
import com.proyecto.service.GestorUsuarios;
import com.proyecto.service.FreeToGameService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        // ── 🔥 Conectar Mongo ─────────────────────────────
        try {
            ConexionMongo.getInstance();
            System.out.println("✅ MongoDB conectado correctamente");
        } catch (Exception e) {
            System.out.println("❌ Error MongoDB: " + e.getMessage());
        }

        // ── Inicializar SQLite ─────────────────────────────
        InicializadorBD.inicializar();

        // ── 🔥 Sincronizar usuarios a Mongo ────────────────
        try {
            GestorUsuarios.getInstance().sincronizarUsuariosMongo();
        } catch (Exception e) {
            System.out.println("❌ Error sincronizando usuarios a Mongo");
            e.printStackTrace();
        }

        // ── 🎮 Verificar conexión API ──────────────────────
        try {

            FreeToGameService gameService =
                    new FreeToGameService();

            int total =
                    gameService.obtenerJuegos().size();

            System.out.println(
                    "✅ API conectada. Juegos encontrados: " + total
            );

        } catch (Exception e) {

            System.out.println(
                    "❌ Error conectando API"
            );

            e.printStackTrace();
        }

        // ── Cargar interfaz ───────────────────────────────
        Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));
        primaryStage.setTitle("Login – Control de Videojuegos");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    @Override
    public void stop() {
        // ── 🔻 Cerrar Mongo ───────────────────────────────
        ConexionMongo.getInstance().cerrar();
        System.out.println("🔌 MongoDB cerrado");
    }

    public static void main(String[] args) {
        launch(args);
    }
}