package com.sofbecxshield.softbecx.repository;

import com.sofbecxshield.softbecx.model.Evidencia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvidenciaRepository extends JpaRepository<Evidencia, Integer> {

    List<Evidencia> findAllByIncidente_Usuario_IdUsuario(Integer idUsuario);

    Optional<Evidencia> findByIdEvidenciaAndIncidente_Usuario_IdUsuario(
            Integer idEvidencia, Integer idUsuario);
}
