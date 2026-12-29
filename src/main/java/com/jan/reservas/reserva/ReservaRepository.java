package com.jan.reservas.reserva;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long>
{
    @EntityGraph(attributePaths = {"socio", "pista"})
    List<Reserva> findAllBySocioIdOrderByInicioAsc(Long idSocio);

    @Query("""
        SELECT r
        FROM Reserva r
        WHERE r.pista.id = :idPista
            AND r.inicio BETWEEN :inicio AND :fin
            AND r.estadoReserva = 'CONFIRMADA'
        ORDER BY r.inicio ASC
    """)
    List<Reserva> getReservasConfirmadasByPistaInicioFin(Long idPista, LocalDateTime inicio, LocalDateTime fin);

    @Query("""
        SELECT COUNT(r) > 0
        FROM Reserva r
        WHERE r.pista.id = :idPista
            AND r.inicio < :fin
            AND r.fin > :inicio
            AND r.estadoReserva = 'CONFIRMADA'
    """)
    boolean existeSolapeConOtrasReservasConfirmadas(@Param("idPista") Long idPista, @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("""
        SELECT COUNT(r)
        FROM Reserva r
        WHERE r.socio.id = :idSocio
            AND r.estadoReserva = 'CONFIRMADA'
            AND r.inicio > :ahora
    """)
    int getNumReservasConfirmadasBySocio(@Param("idSocio") Long idSocio, @Param("ahora") LocalDateTime ahora);
}
