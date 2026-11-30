package com.electrotrack.usuarios.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false, unique = true)
    private String rut;


    @Column(nullable = false)
    private String nombre;


    @JsonIgnore
    @Column(nullable = false)
    private String password;


    @Column(nullable = false)
    private String rol = "TRABAJADOR";


    @Column(nullable = false)
    private String estado = "PENDIENTE";


    public Usuario() {
    }


    public Long getId() {
        return id;

    }


    public void setId(Long id) {
        this.id = id;

    }


    public String getRut() {
        return rut;

    }


    public void setRut(String rut) {
        this.rut = rut;

    }


    public String getNombre() {
        return nombre;

    }


    public void setNombre(String nombre) {
        this.nombre = nombre;

    }


    public String getPassword() {
        return password;

    }


    public void setPassword(String password) {
        this.password = password;

    }


    public String getRol() {
        return rol;

    }


    public void setRol(String rol) {
        this.rol = rol;

    }


    public String getEstado() {
        return estado;

    }


    public void setEstado(String estado) {
        this.estado = estado;
        
    }
}