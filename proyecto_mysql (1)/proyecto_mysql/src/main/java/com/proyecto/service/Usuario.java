package com.proyecto.service;

public class Usuario {
    private String nombreUsuario;
    private String password;
    private String rol; // "normal" o "consumidor"

    public Usuario(String nombreUsuario, String password, String rol) {
        this.nombreUsuario = nombreUsuario;
        this.password = password;
        this.rol = rol;
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public String getPassword() { return password; }
    public String getRol() { return rol; }
}
