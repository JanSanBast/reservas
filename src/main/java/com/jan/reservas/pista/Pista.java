package com.jan.reservas.pista;

import com.jan.reservas.deporte.Deporte;
import jakarta.persistence.*;

@Entity
@Table(name = "PISTA")
public class Pista
{
    private Long id;

    private String nombre;

    private Deporte deporte;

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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_DEPORTE")
    public Deporte getDeporte() {
        return deporte;
    }

    public void setDeporte(Deporte deporte) {
        this.deporte = deporte;
    }
}
