package com.sofbecxshield.softbecx.service;

import com.sofbecxshield.softbecx.model.AnalisisRiesgo;
import com.sofbecxshield.softbecx.model.Recomendacion;
import com.sofbecxshield.softbecx.repository.AnalisisRiesgoRepository;
import com.sofbecxshield.softbecx.repository.RecomendacionRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class RecomendacionService {

    private final RecomendacionRepository recomendacionRepository;
    private final AnalisisRiesgoRepository analisisRiesgoRepository;

    public RecomendacionService(
            RecomendacionRepository recomendacionRepository,
            AnalisisRiesgoRepository analisisRiesgoRepository) {

        this.recomendacionRepository = recomendacionRepository;
        this.analisisRiesgoRepository = analisisRiesgoRepository;
    }

    private Jwt obtenerTokenAutenticado() {

        Authentication autenticacion =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null
                || !(autenticacion.getPrincipal() instanceof Jwt jwt)) {

            throw new AccessDeniedException(
                    "No se pudo identificar al usuario autenticado.");
        }

        return jwt;
    }

    private Integer obtenerIdUsuarioAutenticado() {

        Object idUsuario = obtenerTokenAutenticado()
                .getClaims().get("userId");

        if (!(idUsuario instanceof Number)) {
            throw new AccessDeniedException(
                    "El token no contiene un identificador válido.");
        }

        return ((Number) idUsuario).intValue();
    }

    private boolean esAdministrador() {

        String rol = obtenerTokenAutenticado().getClaimAsString("rol");

        return "ADMIN".equals(rol);
    }

    private void verificarAdministrador() {

        if (!esAdministrador()) {
            throw new AccessDeniedException(
                    "Solo un administrador puede realizar esta operación.");
        }
    }

    public List<Recomendacion> listarRecomendaciones() {

        if (esAdministrador()) {
            return recomendacionRepository.findAll();
        }

        return recomendacionRepository
                .findAllByAnalisisRiesgo_Incidente_Usuario_IdUsuario(
                        obtenerIdUsuarioAutenticado());
    }

    public Optional<Recomendacion> buscarRecomendacionPorId(Integer id) {

        if (esAdministrador()) {
            return recomendacionRepository.findById(id);
        }

        return recomendacionRepository
                .findByIdRecomendacionAndAnalisisRiesgo_Incidente_Usuario_IdUsuario(
                        id, obtenerIdUsuarioAutenticado());
    }

    public Recomendacion guardarRecomendacion(
            Recomendacion recomendacion) {

        verificarAdministrador();

        if (recomendacion.getAnalisisRiesgo() == null
                || recomendacion.getAnalisisRiesgo().getIdAnalisis() == null) {

            throw new IllegalArgumentException(
                    "La recomendación debe estar asociada a un análisis de riesgo.");
        }

        Integer idAnalisis =
                recomendacion.getAnalisisRiesgo().getIdAnalisis();

        AnalisisRiesgo analisis = analisisRiesgoRepository.findById(idAnalisis)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el análisis de riesgo con ID: " + idAnalisis));

        recomendacion.setAnalisisRiesgo(analisis);

        return recomendacionRepository.save(recomendacion);
    }

    public Recomendacion actualizarRecomendacion(
            Integer id, Recomendacion recomendacion) {

        verificarAdministrador();

        Optional<Recomendacion> recomendacionExistente =
                recomendacionRepository.findById(id);

        if (recomendacionExistente.isEmpty()) {
            return null;
        }

        Recomendacion recomendacionActual =
                recomendacionExistente.get();

        recomendacionActual.setTitulo(recomendacion.getTitulo());
        recomendacionActual.setDescripcion(recomendacion.getDescripcion());
        recomendacionActual.setPrioridad(recomendacion.getPrioridad());

        if (recomendacion.getAnalisisRiesgo() == null
                || recomendacion.getAnalisisRiesgo().getIdAnalisis() == null) {

            throw new IllegalArgumentException(
                    "La recomendación debe estar asociada a un análisis de riesgo.");
        }

        Integer idAnalisis =
                recomendacion.getAnalisisRiesgo().getIdAnalisis();

        AnalisisRiesgo analisis = analisisRiesgoRepository.findById(idAnalisis)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el análisis de riesgo con ID: " + idAnalisis));

        recomendacionActual.setAnalisisRiesgo(analisis);

        return recomendacionRepository.save(recomendacionActual);
    }

    public void eliminarRecomendacion(Integer id) {

        verificarAdministrador();

        recomendacionRepository.deleteById(id);
    }
}