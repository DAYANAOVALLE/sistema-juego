package com.proyecto.service;

public class JuegoBiblioteca {

    private int id;

    private String nombreUsuario;

    private String titulo;
    private String genero;
    private String plataforma;
    private String publisher;

    private String estadoEmocional;
    private String comentario;

    public JuegoBiblioteca(
            int id,
            String nombreUsuario,
            String titulo,
            String genero,
            String plataforma,
            String publisher,
            String estadoEmocional,
            String comentario
    ) {

        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.titulo = titulo;
        this.genero = genero;
        this.plataforma = plataforma;
        this.publisher = publisher;
        this.estadoEmocional = estadoEmocional;
        this.comentario = comentario;
    }

    public int getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getGenero() {
        return genero;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public String getPublisher() {
        return publisher;
    }

    public String getEstadoEmocional() {
        return estadoEmocional;
    }

    public String getComentario() {
        return comentario;
    }
}