package com.jan.reservas.reserva;

import com.jan.reservas.pista.Pista;
import com.jan.reservas.socio.Socio;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "RESERVA")
public class Reserva
{
    public enum EstadoReserva
    {
        CONFIRMADA("CONFIRMADA"),
        CANCELADA("CANCELADA");
        private final String nombre;

        EstadoReserva(String nombre)
        {
            this.nombre = nombre;
        }

        public String getNombre() {
            return nombre;
        }
    }

    protected Reserva()
    {}

    public Reserva(Socio socio, Pista pista, LocalDateTime inicio, LocalDateTime fin)
    {
        this.socio = socio;
        this.pista = pista;

        this.inicio = inicio;
        this.fin = fin;

        this.estadoReserva = EstadoReserva.CONFIRMADA;
        this.creadaEn = LocalDateTime.now();
    }

    private Long id;

    private Socio socio;

    private Pista pista;

    private EstadoReserva estadoReserva;

    private LocalDateTime inicio;

    private LocalDateTime fin;

    private LocalDateTime creadaEn;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_SOCIO")
    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PISTA")
    public Pista getPista() {
        return pista;
    }

    public void setPista(Pista pista) {
        this.pista = pista;
    }

    @Enumerated(EnumType.STRING)
    public EstadoReserva getEstadoReserva() {
        return estadoReserva;
    }

    public void setEstadoReserva(EstadoReserva estadoReserva) {
        this.estadoReserva = estadoReserva;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public void setFin(LocalDateTime fin) {
        this.fin = fin;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public void setCreadaEn(LocalDateTime creadaEn) {
        this.creadaEn = creadaEn;
    }
}
