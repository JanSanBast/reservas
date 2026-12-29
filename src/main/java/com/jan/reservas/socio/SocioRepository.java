package com.jan.reservas.socio;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface SocioRepository extends JpaRepository<Socio, Long>
{
    List<Socio> findAllByOrderByNombre();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Socio> findWithLockById(Long idSocio);

    Optional<Socio> findByEmail(String email);
}
