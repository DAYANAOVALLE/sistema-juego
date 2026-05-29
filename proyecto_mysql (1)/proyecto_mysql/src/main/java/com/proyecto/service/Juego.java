package com.proyecto.service;

public class Juego {

    private String titulo;
    private String genero;
    private String plataforma;
    private String publisher;

    public Juego(String titulo,
                 String genero,
                 String plataforma,
                 String publisher) {

        this.titulo = titulo;
        this.genero = genero;
        this.plataforma = plataforma;
        this.publisher = publisher;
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
}