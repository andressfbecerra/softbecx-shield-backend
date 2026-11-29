package com.sofbecxshield.softbecx.service;

import com.sofbecxshield.softbecx.model.AnalisisRiesgo;
import com.sofbecxshield.softbecx.model.Incidente;
import com.sofbecxshield.softbecx.model.Recomendacion;
import com.sofbecxshield.softbecx.repository.AnalisisRiesgoRepository;
import com.sofbecxshield.softbecx.repository.IncidenteRepository;
import com.sofbecxshield.softbecx.repository.RecomendacionRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalisisRiesgoService {

    private final AnalisisRiesgoRepository analisisRiesgoRepository;
    private final IncidenteRepository incidenteRepository;
    private final RecomendacionRepository recomendacionRepository;
    private final MotorReglasService motorReglasService;
    private final GeneradorRecomendacionesService generadorRecomendacionesService;

    public AnalisisRiesgoService(
            AnalisisRiesgoRepository analisisRiesgoRepository,
            IncidenteRepository incidenteRepository,
            RecomendacionRepository recomendacionRepository,
            MotorReglasService motorReglasService,
            GeneradorRecomendacionesService generadorRecomendacionesService) {

        this.analisisRiesgoRepository = analisisRiesgoRepository;
        this.incidenteRepository = incidenteRepository;
        this.recomendacionRepository = recomendacionRepository;
        this.motorReglasService = motorReglasService;
        this.generadorRecomendacionesService = generadorRecomendacionesService;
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

    private void verificarPropiedadDelIncidente(Incidente incidente) {

        if (esAdministrador()) {
            return;
        }

        if (incidente.getUsuario() == null
                || incidente.getUsuario().getIdUsuario() == null
                || !incidente.getUsuario().getIdUsuario()
                        .equals(obtenerIdUsuarioAutenticado())) {

            throw new AccessDeniedException(
                    "No tienes permisos sobre este incidente.");
        }
    }

    public List<AnalisisRiesgo> listarAnalisisRiesgo() {

        if (esAdministrador()) {
            return analisisRiesgoRepository.findAll();
        }

        return analisisRiesgoRepository
                .findAllByIncidente_Usuario_IdUsuario(
                        obtenerIdUsuarioAutenticado());
    }

    public Optional<AnalisisRiesgo> buscarAnalisisRiesgoPorId(
            Integer id) {

        if (esAdministrador()) {
            return analisisRiesgoRepository.findById(id);
        }

        return analisisRiesgoRepository
                .findByIdAnalisisAndIncidente_Usuario_IdUsuario(
                        id, obtenerIdUsuarioAutenticado());
    }

    public AnalisisRiesgo guardarAnalisisRiesgo(
            AnalisisRiesgo analisis) {

        verificarAdministrador();

        if (analisis.getIncidente() == null
                || analisis.getIncidente().getIdIncidente() == null) {

            throw new IllegalArgumentException(
                    "El análisis debe estar asociado a un incidente.");
        }

        Integer idIncidente =
                analisis.getIncidente().getIdIncidente();

        Incidente incidente = incidenteRepository.findById(idIncidente)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el incidente con ID: " + idIncidente));

        analisis.setIncidente(incidente);

        return analisisRiesgoRepository.save(analisis);
    }

    @Transactional
    public AnalisisRiesgo analizarIncidente(Integer idIncidente) {

        Incidente incidente = incidenteRepository.findById(idIncidente)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el incidente con ID: " + idIncidente));

        verificarPropiedadDelIncidente(incidente);

        MotorReglasService.ResultadoAnalisis resultado =
                motorReglasService.analizar(incidente);

        AnalisisRiesgo analisis = new AnalisisRiesgo();

        analisis.setPuntajeRiesgo(
                BigDecimal.valueOf(resultado.getPuntaje()));

        analisis.setNivelRiesgo(resultado.getNivel());

        analisis.setExplicacion(resultado.getExplicacion());

        analisis.setMetodoAnalisis("REGLAS");

        analisis.setIncidente(incidente);

        AnalisisRiesgo analisisGuardado =
                analisisRiesgoRepository.save(analisis);

        List<Recomendacion> recomendaciones =
                generadorRecomendacionesService.generarRecomendaciones(
                        resultado.getSenalesDetectadas());

        for (Recomendacion recomendacion : recomendaciones) {
            recomendacion.setAnalisisRiesgo(analisisGuardado);
        }

        recomendacionRepository.saveAll(recomendaciones);

        return analisisGuardado;
    }

    public AnalisisRiesgo actualizarAnalisisRiesgo(
            Integer id, AnalisisRiesgo analisis) {

        verificarAdministrador();

        Optional<AnalisisRiesgo> analisisExistente =
                analisisRiesgoRepository.findById(id);

        if (analisisExistente.isEmpty()) {
            return null;
        }

        AnalisisRiesgo analisisActual = analisisExistente.get();

        analisisActual.setPuntajeRiesgo(
                analisis.getPuntajeRiesgo());

        analisisActual.setNivelRiesgo(
                analisis.getNivelRiesgo());

        analisisActual.setExplicacion(
                analisis.getExplicacion());

        analisisActual.setMetodoAnalisis(
                analisis.getMetodoAnalisis());

        if (analisis.getIncidente() == null
                || analisis.getIncidente().getIdIncidente() == null) {

            throw new IllegalArgumentException(
                    "El análisis debe estar asociado a un incidente.");
        }

        Integer idIncidente =
                analisis.getIncidente().getIdIncidente();

        Incidente incidente = incidenteRepository.findById(idIncidente)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el incidente con ID: " + idIncidente));

        analisisActual.setIncidente(incidente);

        return analisisRiesgoRepository.save(analisisActual);
    }

    public void eliminarAnalisisRiesgo(Integer id) {

        verificarAdministrador();

        analisisRiesgoRepository.deleteById(id);
    }
}