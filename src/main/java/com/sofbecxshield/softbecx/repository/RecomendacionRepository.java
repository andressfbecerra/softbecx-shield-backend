package com.sofbecxshield.softbecx.repository;

import com.sofbecxshield.softbecx.model.Recomendacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecomendacionRepository extends JpaRepository<Recomendacion, Integer> {

    List<Recomendacion> findAllByAnalisisRiesgo_Incidente_Usuario_IdUsuario(
            Integer idUsuario);

    Optional<Recomendacion> findByIdRecomendacionAndAnalisisRiesgo_Incidente_Usuario_IdUsuario(
            Integer idRecomendacion, Integer idUsuario);
}