package com.proyecto.controllers;

import com.proyecto.service.GestorRegistros;
import com.proyecto.service.Registro;
import com.proyecto.service.Usuario;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import java.util.List;

public class Controller {

    @FXML private Slider sliderEstado;
    @FXML private Label labelEstado;
    @FXML private TextField horasJuegoField;
    @FXML private TextField horasProductivasField;
    @FXML private ComboBox<String> generoCombo;
    @FXML private TextField edadField;
    @FXML private Button btnGuardarRegistro;
    @FXML private Button btnMisRegistros;
    @FXML private Button btnVerRegistros;
    @FXML private Button btnExportar;
    @FXML private Button btnApiGames;
    private String rol = "normal";
    private String nombreUsuario = "anonimo";
    private int sesionId = -1;

    // ══════════════════════════════════════════
    //  SESIÓN
    // ══════════════════════════════════════════

    public void setUsuario(Usuario usuario, int sesionId) {

        this.nombreUsuario = usuario.getNombreUsuario();
        this.rol = usuario.getRol();
        this.sesionId = sesionId;

        configurarVistaPorRol();
    }

    public void setRol(String rol) {

        this.rol = rol;

        configurarVistaPorRol();
    }

    // ══════════════════════════════════════════
    //  INIT
    // ══════════════════════════════════════════

    @FXML
    public void initialize() {

        if (generoCombo.getItems().isEmpty()) {

            generoCombo.getItems().addAll(
                    "Masculino",
                    "Femenino",
                    "Otro",
                    "Prefiero no decir"
            );
        }

        sliderEstado.valueProperty().addListener(
                new ChangeListener<Number>() {

                    @Override
                    public void changed(
                            ObservableValue<? extends Number> obs,
                            Number oldValue,
                            Number newValue
                    ) {

                        actualizarEstadoLabel(
                                newValue.doubleValue()
                        );
                    }
                }
        );

        actualizarEstadoLabel(sliderEstado.getValue());
    }

    // ══════════════════════════════════════════
    //  CONFIGURAR VISTA
    // ══════════════════════════════════════════

    private void configurarVistaPorRol() {

        if ("consumidor".equals(rol)) {

            // =========================
            // OCULTAR FORMULARIO
            // =========================
            horasJuegoField.setDisable(true);
            horasProductivasField.setDisable(true);
            edadField.setDisable(true);
            generoCombo.setDisable(true);
            sliderEstado.setDisable(true);

            // =========================
            // OCULTAR BOTONES
            // =========================
            if (btnGuardarRegistro != null) {
                btnGuardarRegistro.setVisible(false);
                btnGuardarRegistro.setManaged(false);
            }

            if (btnMisRegistros != null) {
                btnMisRegistros.setVisible(false);
                btnMisRegistros.setManaged(false);
            }

            // =========================
            // MOSTRAR BOTONES CONSUMIDOR
            // =========================
            if (btnVerRegistros != null) {
                btnVerRegistros.setVisible(true);
                btnVerRegistros.setManaged(true);
            }

            if (btnExportar != null) {
                btnExportar.setVisible(true);
                btnExportar.setManaged(true);
            }

            // =========================
            // OCULTAR API
            // =========================
            if (btnApiGames != null) {
                btnApiGames.setVisible(false);
                btnApiGames.setManaged(false);
            }

        } else {

            // =========================
            // MOSTRAR BOTONES NORMALES
            // =========================
            if (btnGuardarRegistro != null) {
                btnGuardarRegistro.setVisible(true);
                btnGuardarRegistro.setManaged(true);
            }

            if (btnMisRegistros != null) {
                btnMisRegistros.setVisible(true);
                btnMisRegistros.setManaged(true);
            }

            if (btnApiGames != null) {
                btnApiGames.setVisible(true);
                btnApiGames.setManaged(true);
            }

            // =========================
            // OCULTAR BOTONES CONSUMIDOR
            // =========================
            if (btnVerRegistros != null) {
                btnVerRegistros.setVisible(false);
                btnVerRegistros.setManaged(false);
            }

            if (btnExportar != null) {
                btnExportar.setVisible(false);
                btnExportar.setManaged(false);
            }
        }
    }

    // ══════════════════════════════════════════
    //  LABEL ESTADO
    // ══════════════════════════════════════════

    private void actualizarEstadoLabel(double valor) {

        if (valor < 20) {
            labelEstado.setText("Muy mal");
        }
        else if (valor < 40) {
            labelEstado.setText("Mal");
        }
        else if (valor < 60) {
            labelEstado.setText("Neutral");
        }
        else if (valor < 80) {
            labelEstado.setText("Bien");
        }
        else {
            labelEstado.setText("Muy bien");
        }
    }

    // ══════════════════════════════════════════
    //  GUARDAR REGISTRO
    // ══════════════════════════════════════════

    @FXML
    private void verificarHoras() {

        if ("consumidor".equals(rol)) {
            return;
        }

        try {

            String genero = generoCombo.getValue();

            if (genero == null || genero.isEmpty()) {

                labelEstado.setText(
                        "Seleccione un género"
                );

                return;
            }

            int edad =
                    Integer.parseInt(
                            edadField.getText()
                    );

            int juego =
                    Integer.parseInt(
                            horasJuegoField.getText()
                    );

            int productivas =
                    Integer.parseInt(
                            horasProductivasField.getText()
                    );

            double sentimiento =
                    sliderEstado.getValue();

            Registro registro =
                    new Registro(
                            genero,
                            edad,
                            sentimiento,
                            juego,
                            productivas
                    );

            int registroId =
                    GestorRegistros.getInstance()
                            .guardarRegistro(
                                    nombreUsuario,
                                    registro
                            );

            // ALERTAS
            if (juego >= 12) {

                GestorRegistros.getInstance()
                        .guardarAlerta(
                                registroId,
                                "ERROR",
                                "El usuario superó 12 horas de juego diarias."
                        );

                mostrarAlerta12Horas();

            } else {

                String tipoAlerta =
                        juego > 5
                                ? "WARNING"
                                : (juego > 3 ? "WARNING" : "INFO");

                GestorRegistros.getInstance()
                        .guardarAlerta(
                                registroId,
                                tipoAlerta,
                                "Horas de juego: " + juego
                        );

                mostrarAlertaPorHoras(juego);
            }

            labelEstado.setText(
                    "Total horas: " +
                            (juego + productivas)
            );

        } catch (NumberFormatException e) {

            labelEstado.setText(
                    "Ingrese números válidos"
            );
        }
    }

    // ══════════════════════════════════════════
    //  VER MIS REGISTROS
    // ══════════════════════════════════════════
    @FXML
    private void abrirEditorRegistro(
            Registro registro,
            ObservableList<Registro> datos
    ) {

        Dialog<Registro> dialog = new Dialog<>();

        dialog.setTitle("Editar registro");

        // =========================
        // CAMPOS
        // =========================
        TextField genero =
                new TextField(registro.getGenero());

        TextField edad =
                new TextField(
                        String.valueOf(registro.getEdad())
                );

        TextField juego =
                new TextField(
                        String.valueOf(registro.getHorasJuego())
                );

        TextField prod =
                new TextField(
                        String.valueOf(registro.getHorasProductivas())
                );

        TextField sentimiento =
                new TextField(
                        String.valueOf(registro.getSentimiento())
                );

        // =========================
        // VALIDACIONES EN TIEMPO REAL
        // =========================

        // SOLO NÚMEROS → EDAD
        edad.textProperty().addListener((obs, oldValue, newValue) -> {

            if (!newValue.matches("\\d*")) {

                edad.setText(
                        newValue.replaceAll("[^\\d]", "")
                );
            }
        });

        // SOLO NÚMEROS → HORAS JUEGO
        juego.textProperty().addListener((obs, oldValue, newValue) -> {

            if (!newValue.matches("\\d*")) {

                juego.setText(
                        newValue.replaceAll("[^\\d]", "")
                );
            }
        });

        // SOLO NÚMEROS → HORAS PRODUCTIVAS
        prod.textProperty().addListener((obs, oldValue, newValue) -> {

            if (!newValue.matches("\\d*")) {

                prod.setText(
                        newValue.replaceAll("[^\\d]", "")
                );
            }
        });

        // SOLO DECIMALES → SENTIMIENTO
        sentimiento.textProperty().addListener((obs, oldValue, newValue) -> {

            if (!newValue.matches("\\d*(\\.\\d*)?")) {

                sentimiento.setText(oldValue);
            }
        });

        // =========================
        // LAYOUT
        // =========================
        VBox box = new VBox(
                10,
                new Label("Género"), genero,
                new Label("Edad"), edad,
                new Label("Horas juego"), juego,
                new Label("Horas productivas"), prod,
                new Label("Sentimiento"), sentimiento
        );

        dialog.getDialogPane().setContent(box);

        // =========================
        // BOTONES
        // =========================
        ButtonType guardar =
                new ButtonType(
                        "Guardar",
                        ButtonBar.ButtonData.OK_DONE
                );

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(
                        guardar,
                        ButtonType.CANCEL
                );

        // =========================
        // GUARDAR CAMBIOS
        // =========================
        dialog.setResultConverter(btn -> {

            if (btn == guardar) {

                try {

                    // =========================
                    // VALIDAR CAMPOS
                    // =========================
                    String generoTexto =
                            genero.getText().trim();

                    int edadValor =
                            Integer.parseInt(
                                    edad.getText().trim()
                            );

                    int juegoValor =
                            Integer.parseInt(
                                    juego.getText().trim()
                            );

                    int prodValor =
                            Integer.parseInt(
                                    prod.getText().trim()
                            );

                    double sentimientoValor =
                            Double.parseDouble(
                                    sentimiento.getText().trim()
                            );

                    // =========================
                    // VALIDACIONES EXTRA
                    // =========================
                    if (generoTexto.isEmpty()) {

                        mostrarInfo(
                                "Error",
                                "El género no puede estar vacío."
                        );

                        return null;
                    }

                    if (edadValor < 0 || edadValor > 120) {

                        mostrarInfo(
                                "Error",
                                "La edad debe estar entre 0 y 120."
                        );

                        return null;
                    }

                    if (juegoValor < 0 || prodValor < 0) {

                        mostrarInfo(
                                "Error",
                                "Las horas no pueden ser negativas."
                        );

                        return null;
                    }

                    if (sentimientoValor < 0 || sentimientoValor > 100) {

                        mostrarInfo(
                                "Error",
                                "El sentimiento debe estar entre 0 y 100."
                        );

                        return null;
                    }

                    // =========================
                    // CREAR NUEVO REGISTRO
                    // =========================
                    Registro nuevo =
                            new Registro(
                                    registro.getId(),
                                    generoTexto,
                                    edadValor,
                                    sentimientoValor,
                                    juegoValor,
                                    prodValor
                            );

                    // =========================
                    // ACTUALIZAR
                    // =========================
                    boolean ok =
                            GestorRegistros.getInstance()
                                    .actualizarRegistro(
                                            registro.getId(),
                                            nombreUsuario,
                                            nuevo
                                    );

                    if (ok) {

                        datos.remove(registro);

                        datos.add(nuevo);

                        mostrarInfo(
                                "OK",
                                "Registro actualizado correctamente"
                        );

                    } else {

                        mostrarInfo(
                                "Error",
                                "No se pudo actualizar"
                        );
                    }

                } catch (NumberFormatException e) {

                    mostrarInfo(
                            "Error",
                            "Los campos numéricos solo aceptan números."
                    );
                }
            }

            return null;
        });

        dialog.showAndWait();
    }
    @FXML
    private void verMisRegistros() {

        List<Registro> registros =
                GestorRegistros.getInstance()
                        .obtenerRegistrosUsuario(nombreUsuario);

        TableView<Registro> tabla = new TableView<>();

        TableColumn<Registro, Integer> colId =
                new TableColumn<>("ID");
        colId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        TableColumn<Registro, String> colGenero =
                new TableColumn<>("Género");
        colGenero.setCellValueFactory(
                new PropertyValueFactory<>("genero")
        );

        TableColumn<Registro, Integer> colEdad =
                new TableColumn<>("Edad");
        colEdad.setCellValueFactory(
                new PropertyValueFactory<>("edad")
        );

        TableColumn<Registro, Integer> colJuego =
                new TableColumn<>("Horas Juego");
        colJuego.setCellValueFactory(
                new PropertyValueFactory<>("horasJuego")
        );

        TableColumn<Registro, Integer> colProd =
                new TableColumn<>("Horas Productivas");
        colProd.setCellValueFactory(
                new PropertyValueFactory<>("horasProductivas")
        );

        tabla.getColumns().addAll(
                colId,
                colGenero,
                colEdad,
                colJuego,
                colProd
        );

        ObservableList<Registro> datos =
                FXCollections.observableArrayList(registros);

        tabla.setItems(datos);

        tabla.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // =========================
        // BOTÓN ELIMINAR
        // =========================
        Button eliminarBtn =
                new Button("🗑 Eliminar seleccionado");

        eliminarBtn.setStyle("""
        -fx-background-color: #dc3545;
        -fx-text-fill: white;
        -fx-font-weight: bold;
    """);

        eliminarBtn.setOnAction(e -> {

            Registro seleccionado =
                    tabla.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                mostrarInfo("Sin selección", "Seleccione un registro.");
                return;
            }

            boolean ok =
                    GestorRegistros.getInstance()
                            .eliminarRegistro(
                                    seleccionado.getId(),
                                    nombreUsuario
                            );

            if (ok) {

                datos.remove(seleccionado);

                mostrarInfo(
                        "Eliminado",
                        "Registro eliminado correctamente."
                );

            } else {
                mostrarInfo("Error", "No se pudo eliminar.");
            }
        });

        // =========================
        // BOTÓN EDITAR
        // =========================
        Button editarBtn =
                new Button("✏ Editar seleccionado");

        editarBtn.setStyle("""
        -fx-background-color: #007bff;
        -fx-text-fill: white;
        -fx-font-weight: bold;
    """);

        editarBtn.setOnAction(e -> {

            Registro seleccionado =
                    tabla.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                mostrarInfo("Sin selección", "Seleccione un registro.");
                return;
            }

            abrirEditorRegistro(seleccionado, datos);
        });

        // =========================
        // LAYOUT
        // =========================
        VBox root =
                new VBox(10,
                        tabla,
                        new HBox(10, editarBtn, eliminarBtn)
                );

        root.setStyle("-fx-padding: 15;");

        Stage stage = new Stage();

        stage.setTitle("Mis registros");

        stage.setScene(
                new Scene(root, 700, 400)
        );

        stage.show();
    }

    // ══════════════════════════════════════════
    //  ALERTAS
    // ══════════════════════════════════════════

    private void mostrarAlerta12Horas() {

        List<String[]> profesionales =
                GestorRegistros.getInstance()
                        .obtenerProfesionales();

        Alert alerta =
                new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("🚨 Alerta");
        alerta.setHeaderText(
                "Has registrado 12 o más horas"
        );

        alerta.setContentText(
                "¿Deseas ver profesionales?"
        );

        ButtonType verDir =
                new ButtonType(
                        "Ver profesionales",
                        ButtonBar.ButtonData.YES
                );

        ButtonType cerrar =
                new ButtonType(
                        "Cerrar",
                        ButtonBar.ButtonData.CANCEL_CLOSE
                );

        alerta.getButtonTypes().setAll(
                verDir,
                cerrar
        );

        alerta.showAndWait().ifPresent(r -> {

            if (r == verDir) {
                mostrarDirectorioProfesionales(
                        profesionales
                );
            }
        });
    }

    private void mostrarDirectorioProfesionales(
            List<String[]> profesionales
    ) {

        StringBuilder sb =
                new StringBuilder();

        sb.append(
                "─── DIRECTORIO ───\n\n"
        );

        for (String[] p : profesionales) {

            sb.append("▸ ")
                    .append(p[0]);

            if (p[1] != null) {
                sb.append(" — ").append(p[1]);
            }

            if (p[4] != null) {
                sb.append("\nInstitución: ")
                        .append(p[4]);
            }

            if (p[2] != null) {
                sb.append("\nTel: ")
                        .append(p[2]);
            }

            if (p[3] != null) {
                sb.append("\nEmail: ")
                        .append(p[3]);
            }

            sb.append("\n\n");
        }

        Alert dir =
                new Alert(Alert.AlertType.INFORMATION);

        dir.setTitle("Profesionales");

        dir.setHeaderText(null);

        dir.setContentText(sb.toString());

        dir.getDialogPane()
                .setMinHeight(Region.USE_PREF_SIZE);

        dir.getDialogPane()
                .setPrefWidth(520);

        dir.showAndWait();
    }

    private void mostrarAlertaPorHoras(int juego) {

        Alert alerta;

        if (juego > 5) {

            alerta =
                    new Alert(Alert.AlertType.WARNING);

            alerta.setTitle("⚠ Horas altas");

            alerta.setContentText(
                    "Considera reducir tus horas."
            );

        } else if (juego > 3) {

            alerta =
                    new Alert(Alert.AlertType.WARNING);

            alerta.setTitle("Horas moderadas");

            alerta.setContentText(
                    "Mantén un equilibrio saludable."
            );

        } else {

            alerta =
                    new Alert(Alert.AlertType.INFORMATION);

            alerta.setTitle("✅ Buen manejo");

            alerta.setContentText(
                    "Tus horas están dentro de un rango saludable."
            );
        }

        alerta.showAndWait();
    }

    // ══════════════════════════════════════════
    //  REGISTROS ANÓNIMOS
    // ══════════════════════════════════════════

    @FXML
    private void mostrarRegistrosAnonimos() {

        if (!"consumidor".equals(rol)) {
            return;
        }

        List<Registro> lista =
                GestorRegistros.getInstance()
                        .obtenerTodosLosRegistros();

        if (lista.isEmpty()) {

            mostrarInfo(
                    "Sin datos",
                    "No hay registros."
            );

            return;
        }

        StringBuilder sb =
                new StringBuilder();

        int i = 1;

        for (Registro r : lista) {

            sb.append("#")
                    .append(i++)
                    .append(" | ")
                    .append(r.getGenero())
                    .append(" | Edad: ")
                    .append(r.getEdad())
                    .append(" | Juego: ")
                    .append(r.getHorasJuego())
                    .append("h\n");
        }

        Alert alerta =
                new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("Datos anónimos");

        alerta.setHeaderText(null);

        alerta.setContentText(sb.toString());

        alerta.getDialogPane()
                .setMinHeight(Region.USE_PREF_SIZE);

        alerta.getDialogPane()
                .setPrefWidth(560);

        alerta.showAndWait();
    }

    // ══════════════════════════════════════════
    //  EXPORTAR CSV
    // ══════════════════════════════════════════

    @FXML
    private void exportarCSV() {

        // Solo consumidores pueden exportar
        if (!"consumidor".equals(rol)) {
            return;
        }

        List<Registro> lista =
                GestorRegistros.getInstance()
                        .obtenerTodosLosRegistros();

        if (lista.isEmpty()) {

            mostrarInfo(
                    "Sin datos",
                    "No hay registros."
            );

            return;
        }

        FileChooser fc = new FileChooser();
        fc.setTitle("Guardar CSV");
        fc.setInitialFileName("datos_anonimos.csv");

        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV", "*.csv")
        );

        Stage stage = (Stage) btnExportar.getScene().getWindow();

        File archivo = fc.showSaveDialog(stage);

        if (archivo == null) {
            return;
        }

        try (FileWriter fw = new FileWriter(archivo)) {

            fw.write("id,genero,edad,horas_juego,horas_productivas,sentimiento\n");

            int i = 1;

            for (Registro r : lista) {
                fw.write(
                        i++ + "," +
                                r.getGenero() + "," +
                                r.getEdad() + "," +
                                r.getHorasJuego() + "," +
                                r.getHorasProductivas() + "," +
                                r.getSentimiento() + "\n"
                );
            }

            // 💾 Guardar exportación (SQLite/MySQL según tu gestor)
            GestorRegistros.getInstance()
                    .guardarExportacion(
                            nombreUsuario,
                            archivo.getAbsolutePath(),
                            lista.size()
                    );

            // 💰 Registrar cobro (SOLO consumidores)
            GestorRegistros.getInstance()
                    .registrarCobroExportacion(
                            nombreUsuario,
                            lista.size()
                    );

            mostrarInfo(
                    "Exportado",
                    "CSV guardado correctamente.\nSe registró el cobro."
            );

        } catch (IOException e) {

            mostrarInfo(
                    "Error",
                    "No se pudo guardar el CSV."
            );
        }
    }

    // ══════════════════════════════════════════
    //  CERRAR SESIÓN
    // ══════════════════════════════════════════

    @FXML
    private void cerrarSesion() {

        Alert conf =
                new Alert(Alert.AlertType.CONFIRMATION);

        conf.setTitle("Cerrar sesión");

        conf.setHeaderText(null);

        conf.setContentText(
                "¿Deseas cerrar sesión?"
        );

        conf.showAndWait().ifPresent(r -> {

            if (r == ButtonType.OK) {

                if (sesionId != -1) {

                    GestorRegistros.getInstance()
                            .cerrarSesion(sesionId, nombreUsuario);
                }

                try {

                    javafx.fxml.FXMLLoader loader =
                            new javafx.fxml.FXMLLoader(
                                    getClass().getResource(
                                            "/login.fxml"
                                    )
                            );

                    javafx.scene.Parent root =
                            loader.load();

                    Stage stage =
                            new Stage();

                    stage.setTitle(
                            "Login – Control de Videojuegos"
                    );

                    stage.setScene(
                            new Scene(root)
                    );

                    stage.show();

                    Stage current =
                            (Stage) sliderEstado
                                    .getScene()
                                    .getWindow();

                    current.close();

                } catch (Exception e) {

                    mostrarInfo(
                            "Error",
                            "No se pudo cerrar sesión."
                    );

                    e.printStackTrace();
                }
            }
        });
    }

    // ══════════════════════════════════════════
    //  UTILIDADES
    // ══════════════════════════════════════════

    private int pct(int parte, int total) {

        return total == 0
                ? 0
                : (int) Math.round(
                (parte * 100.0) / total
        );
    }

    private void mostrarInfo(
            String titulo,
            String contenido
    ) {

        Alert a =
                new Alert(Alert.AlertType.INFORMATION);

        a.setTitle(titulo);

        a.setHeaderText(null);

        a.setContentText(contenido);

        a.showAndWait();
    }
    @FXML
    private void abrirJuegosAPI() {

        if ("consumidor".equals(rol)) {

            mostrarInfo(
                    "Acceso denegado",
                    "Solo usuarios normales pueden acceder."
            );

            return;
        }

        try {

            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(
                            getClass().getResource("/juegos.fxml")
                    );

            javafx.scene.Parent root =
                    loader.load();

            ApiGamesController controller =
                    loader.getController();

            controller.setUsuario(nombreUsuario);

            Stage stage =
                    new Stage();

            stage.setTitle("FreeToGame API");

            stage.setScene(
                    new Scene(root, 900, 500)
            );

            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarInfo(
                    "Error",
                    "No se pudo abrir API."
            );
        }
    }
}