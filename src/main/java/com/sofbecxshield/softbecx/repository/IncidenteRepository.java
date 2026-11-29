package com.sofbecxshield.softbecx.repository;

import com.sofbecxshield.softbecx.model.Incidente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IncidenteRepository extends JpaRepository<Incidente, Integer> {

    List<Incidente> findAllByUsuario_IdUsuario(Integer idUsuario);

    Optional<Incidente> findByIdIncidenteAndUsuario_IdUsuario(
            Integer idIncidente, Integer idUsuario);
}