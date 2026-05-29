package com.proyecto.service;

public class Registro {

    private int id;
    private String genero;
    private int edad;
    private double sentimiento;
    private int horasJuego;
    private int horasProductivas;

    // =========================
    // CONSTRUCTOR COMPLETO
    // =========================
    public Registro(int id, String genero, int edad,
                    double sentimiento,
                    int horasJuego,
                    int horasProductivas) {

        this.id = id;
        this.genero = genero;
        this.edad = edad;
        this.sentimiento = sentimiento;
        this.horasJuego = horasJuego;
        this.horasProductivas = horasProductivas;
    }

    // constructor sin ID
    public Registro(String genero, int edad,
                    double sentimiento,
                    int horasJuego,
                    int horasProductivas) {

        this(0, genero, edad, sentimiento,
                horasJuego, horasProductivas);
    }

    // =========================
    // GETTERS
    // =========================
    public int getId() {
        return id;
    }

    public String getGenero() {
        return genero;
    }

    public int getEdad() {
        return edad;
    }

    public double getSentimiento() {
        return sentimiento;
    }

    public int getHorasJuego() {
        return horasJuego;
    }

    public int getHorasProductivas() {
        return horasProductivas;
    }

    // =========================
    // 🔥 SETTERS (CLAVE PARA EDITAR)
    // =========================
    public void setId(int id) {
        this.id = id;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public void setSentimiento(double sentimiento) {
        this.sentimiento = sentimiento;
    }

    public void setHorasJuego(int horasJuego) {
        this.horasJuego = horasJuego;
    }

    public void setHorasProductivas(int horasProductivas) {
        this.horasProductivas = horasProductivas;
    }

    // =========================
    // 🔥 UTILIDAD PARA ACTUALIZAR RÁPIDO
    // =========================
    public void actualizarDesde(Registro r) {

        this.genero = r.genero;
        this.edad = r.edad;
        this.sentimiento = r.sentimiento;
        this.horasJuego = r.horasJuego;
        this.horasProductivas = r.horasProductivas;
    }
}