package com.jan.reservas.pista;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PistaRepository extends JpaRepository<Pista, Long>
{
    @EntityGraph(attributePaths = "deporte")
    List<Pista> findAllByOrderByNombre();
}
