package com.jan.reservas.socio;

import jakarta.persistence.*;

@Entity
@Table(name = "SOCIO")
public class Socio
{
    public enum Rol
    {
        SOCIO("SOCIO"),
        ADMIN("ADMIN");

        private final String nombre;

        Rol(String nombre)
        {
            this.nombre = nombre;
        }

        public String getNombre()
        {
            return nombre;
        }
    }
    private Long id;

    private String nombre;

    private String email;

    private String contrasena;

    private Rol rol;

    public Socio()
    {
        this.rol = Rol.SOCIO;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String name) {
        this.nombre = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    @Enumerated(EnumType.STRING)
    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
