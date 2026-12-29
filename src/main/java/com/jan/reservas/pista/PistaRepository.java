package com.jan.reservas.pista;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface PistaRepository extends JpaRepository<Pista, Long>
{
    @EntityGraph(attributePaths = "deporte")
    List<Pista> findAllByOrderByNombre();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Pista> findWithLockById(Long idPista);
}
