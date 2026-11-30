package com.sofbecxshield.softbecx.service;

import com.sofbecxshield.softbecx.model.Evidencia;
import com.sofbecxshield.softbecx.model.Incidente;
import com.sofbecxshield.softbecx.repository.EvidenciaRepository;
import com.sofbecxshield.softbecx.repository.IncidenteRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class EvidenciaService {

    private final EvidenciaRepository evidenciaRepository;
    private final IncidenteRepository incidenteRepository;

    public EvidenciaService(
            EvidenciaRepository evidenciaRepository,
            IncidenteRepository incidenteRepository) {
        this.evidenciaRepository = evidenciaRepository;
        this.incidenteRepository = incidenteRepository;
    }

    private Jwt obtenerJwt() {
        var autenticacion = SecurityContextHolder.getContext()
                .getAuthentication();

        if (!(autenticacion instanceof JwtAuthenticationToken jwtAuth)) {
            throw new AccessDeniedException(
                    "No se pudo identificar al usuario autenticado.");
        }

        return jwtAuth.getToken();
    }

    private Integer obtenerIdUsuario() {
        Object idUsuario = obtenerJwt().getClaim("userId");

        if (!(idUsuario instanceof Number)) {
            throw new AccessDeniedException(
                    "El identificador del usuario autenticado no es valido.");
        }

        return ((Number) idUsuario).intValue();
    }

    private boolean esAdmin() {
        return "ADMIN".equals(obtenerJwt().getClaimAsString("rol"));
    }

    private Evidencia buscarEvidenciaAutorizada(Integer id) {
        if (esAdmin()) {
            return evidenciaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe la evidencia con ID: " + id));
        }

        return evidenciaRepository
                .findByIdEvidenciaAndIncidente_Usuario_IdUsuario(
                        id, obtenerIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la evidencia solicitada."));
    }

    private Incidente buscarIncidenteAutorizado(Integer idIncidente) {
        if (esAdmin()) {
            return incidenteRepository.findById(idIncidente)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el incidente con ID: " + idIncidente));
        }

        return incidenteRepository
                .findByIdIncidenteAndUsuario_IdUsuario(
                        idIncidente, obtenerIdUsuario())
                .orElseThrow(() -> new AccessDeniedException(
                        "No tienes permiso para asociar evidencias a este incidente."));
    }

    public List<Evidencia> listarEvidencias() {
        if (esAdmin()) {
            return evidenciaRepository.findAll();
        }

        return evidenciaRepository
                .findAllByIncidente_Usuario_IdUsuario(obtenerIdUsuario());
    }

    public Optional<Evidencia> buscarEvidenciaPorId(Integer id) {
        if (esAdmin()) {
            return evidenciaRepository.findById(id);
        }

        return evidenciaRepository
                .findByIdEvidenciaAndIncidente_Usuario_IdUsuario(
                        id, obtenerIdUsuario());
    }

    public Evidencia guardarEvidencia(Evidencia evidencia) {
        if (evidencia.getIncidente() == null
                || evidencia.getIncidente().getIdIncidente() == null) {
            throw new IllegalArgumentException(
                    "La evidencia debe estar asociada a un incidente.");
        }

        Integer idIncidente = evidencia.getIncidente().getIdIncidente();

        Incidente incidente = buscarIncidenteAutorizado(idIncidente);

        evidencia.setIncidente(incidente);

        return evidenciaRepository.save(evidencia);
    }

    public Evidencia actualizarEvidencia(Integer id, Evidencia evidencia) {
        if (!esAdmin()) {
            throw new AccessDeniedException(
                    "Solo el administrador puede actualizar evidencias.");
        }

        Evidencia evidenciaActual = buscarEvidenciaAutorizada(id);

        evidenciaActual.setNombreArchivo(evidencia.getNombreArchivo());
        evidenciaActual.setTipoArchivo(evidencia.getTipoArchivo());
        evidenciaActual.setRutaArchivo(evidencia.getRutaArchivo());

        if (evidencia.getIncidente() == null
                || evidencia.getIncidente().getIdIncidente() == null) {
            throw new IllegalArgumentException(
                    "La evidencia debe estar asociada a un incidente.");
        }

        Integer idIncidente = evidencia.getIncidente().getIdIncidente();
        Incidente incidente = buscarIncidenteAutorizado(idIncidente);

        evidenciaActual.setIncidente(incidente);

        return evidenciaRepository.save(evidenciaActual);
    }

    public void eliminarEvidencia(Integer id) {
        if (!esAdmin()) {
            throw new AccessDeniedException(
                    "Solo el administrador puede eliminar evidencias.");
        }

        Evidencia evidencia = buscarEvidenciaAutorizada(id);
        evidenciaRepository.delete(evidencia);
    }
}
