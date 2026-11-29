package com.sofbecxshield.softbecx.repository;

import com.sofbecxshield.softbecx.model.AnalisisRiesgo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnalisisRiesgoRepository extends JpaRepository<AnalisisRiesgo, Integer> {

    List<AnalisisRiesgo> findAllByIncidente_Usuario_IdUsuario(Integer idUsuario);

    Optional<AnalisisRiesgo> findByIdAnalisisAndIncidente_Usuario_IdUsuario(
            Integer idAnalisis, Integer idUsuario);
}