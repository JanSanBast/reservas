package com.jan.reservas.deporte;

import jakarta.persistence.*;

@Entity
@Table(name = "DEPORTE")
public class Deporte
{
    private Long id;

    private String nombre;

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

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
