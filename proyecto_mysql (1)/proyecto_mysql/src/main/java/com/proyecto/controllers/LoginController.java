package com.proyecto.controllers;

import com.proyecto.service.GestorRegistros;
import com.proyecto.service.GestorUsuarios;
import com.proyecto.service.Usuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.*;

public class LoginController {

    @FXML private TextField usuarioField;
    @FXML private PasswordField passwordField;
    @FXML private Label mensajeLabel;

    @FXML
    private void handleLogin() {
        String nombre = usuarioField.getText().trim();
        String password = passwordField.getText();

        if (nombre.isEmpty() || password.isEmpty()) {
            mensajeLabel.setText("⚠ Ingrese usuario y contraseña.");
            return;
        }

        Usuario usuario = GestorUsuarios.getInstance().autenticar(nombre, password);

        if (usuario != null) {
            // Abrir sesión en BD
            int sesionId = GestorRegistros.getInstance().abrirSesion(nombre, usuario.getRol());
            try {
                abrirFormulario(usuario, sesionId);
            } catch (Exception e) {
                mensajeLabel.setText("Error al abrir la aplicación.");
                e.printStackTrace();
            }
        } else {
            mensajeLabel.setText("Usuario o contraseña incorrectos ❌");
        }
    }

    @FXML
    private void handleCrearCuenta() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/registro_usuario.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Crear cuenta");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            mensajeLabel.setText("Error al abrir el registro.");
            e.printStackTrace();
        }
    }

    private void abrirFormulario(Usuario usuario, int sesionId) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/sample.fxml"));
        Parent root = loader.load();

        Controller controller = loader.getController();
        controller.setUsuario(usuario, sesionId);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Formulario de registro");
        stage.show();

        Stage current = (Stage) usuarioField.getScene().getWindow();
        current.close();
    }
}
