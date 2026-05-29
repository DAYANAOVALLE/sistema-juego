package com.proyecto.controllers;

import com.proyecto.service.GestorUsuarios;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegistroController {

    @FXML private TextField nuevoUsuarioField;
    @FXML private PasswordField nuevoPasswordField;
    @FXML private PasswordField confirmarPasswordField;
    @FXML private ComboBox<String> rolCombo;
    @FXML private TextField codigoConsumidorField;
    @FXML private Label mensajeLabel;

    // Código secreto para registrarse como consumidor
    private static final String CODIGO_CONSUMIDOR = "INVEST2024";

    @FXML
    public void initialize() {
        rolCombo.getItems().addAll("Normal", "Consumidor");
        rolCombo.setValue("Normal");
        codigoConsumidorField.setVisible(false);

        rolCombo.setOnAction(e -> {
            codigoConsumidorField.setVisible("Consumidor".equals(rolCombo.getValue()));
        });
    }

    @FXML
    private void handleRegistrar() {
        String nombre = nuevoUsuarioField.getText().trim();
        String password = nuevoPasswordField.getText();
        String confirmar = confirmarPasswordField.getText();
        String rol = rolCombo.getValue();

        // Validaciones básicas
        if (nombre.isEmpty() || password.isEmpty()) {
            mensajeLabel.setText("⚠ Complete todos los campos.");
            return;
        }
        if (!password.equals(confirmar)) {
            mensajeLabel.setText("⚠ Las contraseñas no coinciden.");
            return;
        }
        if (password.length() < 4) {
            mensajeLabel.setText("⚠ La contraseña debe tener al menos 4 caracteres.");
            return;
        }
        if ("Consumidor".equals(rol)) {
            if (!CODIGO_CONSUMIDOR.equals(codigoConsumidorField.getText().trim())) {
                mensajeLabel.setText("⚠ Código de consumidor incorrecto.");
                return;
            }
        }

        boolean ok = GestorUsuarios.getInstance().registrarUsuario(
                nombre, password, rol.toLowerCase()
        );

        if (ok) {
            mostrarExito("Usuario '" + nombre + "' registrado correctamente.");
            cerrarVentana();
        } else {
            mensajeLabel.setText("⚠ Ese nombre de usuario ya existe.");
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void mostrarExito(String msg) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Registro exitoso");
        alerta.setHeaderText(null);
        alerta.setContentText(msg);
        alerta.showAndWait();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) nuevoUsuarioField.getScene().getWindow();
        stage.close();
    }
}
