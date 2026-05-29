package com.proyecto.controllers;

import com.proyecto.service.FreeToGameService;
import com.proyecto.service.GestorRegistros;
import com.proyecto.service.Juego;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.Scene;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import java.util.List;

public class ApiGamesController {

    @FXML
    private TableView<Juego> tablaJuegos;

    @FXML
    private TableColumn<Juego, String> colTitulo;

    @FXML
    private TableColumn<Juego, String> colGenero;

    @FXML
    private TableColumn<Juego, String> colPlataforma;

    @FXML
    private TableColumn<Juego, String> colPublisher;

    private String nombreUsuario;

    public void setUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    @FXML
    public void initialize() {

        colTitulo.setCellValueFactory(
                new PropertyValueFactory<>("titulo")
        );

        colGenero.setCellValueFactory(
                new PropertyValueFactory<>("genero")
        );

        colPlataforma.setCellValueFactory(
                new PropertyValueFactory<>("plataforma")
        );

        colPublisher.setCellValueFactory(
                new PropertyValueFactory<>("publisher")
        );

        cargarDatos();
    }

    private void cargarDatos() {

        FreeToGameService service =
                new FreeToGameService();

        List<Juego> juegos =
                service.obtenerJuegos();

        ObservableList<Juego> datos =
                FXCollections.observableArrayList(juegos);

        tablaJuegos.setItems(datos);
    }

    // ====================================
    // AGREGAR BIEN
    // ====================================

    @FXML
    private void agregarBien() {

        agregarJuego("BIEN");
    }

    // ====================================
    // AGREGAR MAL
    // ====================================

    @FXML
    private void agregarMal() {

        agregarJuego("MAL");
    }

    private void agregarJuego(String estado) {

        Juego juego =
                tablaJuegos.getSelectionModel().getSelectedItem();

        if (juego == null) {

            mostrarInfo(
                    "Seleccione juego",
                    "Seleccione un juego."
            );

            return;
        }

        TextInputDialog comentario =
                new TextInputDialog();

        comentario.setTitle("Comentario");

        comentario.setHeaderText(
                "Comentario opcional"
        );

        comentario.showAndWait().ifPresent(texto -> {

            GestorRegistros.getInstance()
                    .guardarJuegoBiblioteca(
                            nombreUsuario,
                            juego,
                            estado,
                            texto
                    );

            mostrarInfo(
                    "Guardado",
                    "Juego agregado a biblioteca."
            );
        });
    }

    // ====================================
    // VER BIBLIOTECA
    // ====================================

    @FXML
    private void verBiblioteca() {

        List<String[]> lista =
                GestorRegistros.getInstance()
                        .obtenerBiblioteca(nombreUsuario);

        TableView<String[]> tabla =
                new TableView<>();

        TableColumn<String[], String> colTitulo =
                new TableColumn<>("Título");

        colTitulo.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue()[1]
                )
        );

        TableColumn<String[], String> colEstado =
                new TableColumn<>("Estado");

        colEstado.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue()[2]
                )
        );

        TableColumn<String[], String> colComentario =
                new TableColumn<>("Comentario");

        colComentario.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue()[3]
                )
        );

        tabla.getColumns().addAll(
                colTitulo,
                colEstado,
                colComentario
        );

        tabla.setItems(
                FXCollections.observableArrayList(lista)
        );

        Button eliminar =
                new Button("🗑 Eliminar");

        Button actualizar =
                new Button("✏ Actualizar");

        eliminar.setOnAction(e -> {

            String[] seleccionado =
                    tabla.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                return;
            }

            int id =
                    Integer.parseInt(seleccionado[0]);

            GestorRegistros.getInstance()
                    .eliminarJuegoBiblioteca(id);

            tabla.getItems().remove(seleccionado);
        });

        actualizar.setOnAction(e -> {

            String[] seleccionado =
                    tabla.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                return;
            }

            int id =
                    Integer.parseInt(seleccionado[0]);

            ChoiceDialog<String> dialog =
                    new ChoiceDialog<>("BIEN");

            dialog.getItems().addAll(
                    "BIEN",
                    "MAL"
            );

            dialog.setTitle("Actualizar estado");

            dialog.showAndWait().ifPresent(estado -> {

                GestorRegistros.getInstance()
                        .actualizarEstadoJuego(
                                id,
                                estado
                        );

                seleccionado[2] = estado;

                tabla.refresh();
            });
        });

        VBox root =
                new VBox(
                        10,
                        tabla,
                        new HBox(10, actualizar, eliminar)
                );

        root.setStyle("-fx-padding: 10;");

        Stage stage =
                new Stage();

        stage.setTitle("Mi Biblioteca");

        stage.setScene(
                new Scene(root, 700, 400)
        );

        stage.show();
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
}