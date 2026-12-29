package com.jan.reservas.informe;

import com.jan.reservas.pista.Pista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface InformeRepository extends JpaRepository<Pista, Long>
{
    @Query(value = """
        SELECT p.id AS "idPista",
               p.nombre AS "nombrePista",
               CAST(:inicioSemana AS DATE) AS "inicioSemana",
               CAST(:finSemana AS DATE) AS "finSemana",
               ROUND(
                COALESCE(SUM(EXTRACT(EPOCH FROM (r.fin - r.inicio)) / 3600), 0)
                /
                ((:horaCierre - :horaApertura) * :diasSemana) * 100
                , 2) AS "porcentajeOcupacion"
        FROM Pista p
        LEFT JOIN Reserva r ON p.id = r.id_pista AND r.inicio BETWEEN :inicioSemana AND :finSemana AND r.estado_reserva = 'CONFIRMADA'
        GROUP BY p.id, p.nombre
        ORDER BY p.id, p.nombre
    """, nativeQuery = true)
    List<OcupacionPistaProjection> getPorcentajeOcupacionPistasBySemana(@Param("inicioSemana") LocalDateTime inicioSemana, @Param("finSemana") LocalDateTime finSemana, @Param("diasSemana") int diasSemana,  @Param("horaApertura") int horaApertura, @Param("horaCierre") int horaCierre);
}
