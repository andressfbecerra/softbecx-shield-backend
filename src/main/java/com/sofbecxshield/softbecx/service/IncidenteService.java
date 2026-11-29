package com.sofbecxshield.softbecx.service;

import com.sofbecxshield.softbecx.model.Incidente;
import com.sofbecxshield.softbecx.model.Usuario;
import com.sofbecxshield.softbecx.repository.IncidenteRepository;
import com.sofbecxshield.softbecx.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncidenteService {

    private final IncidenteRepository incidenteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AnalisisRiesgoService analisisRiesgoService;

    public IncidenteService(
            IncidenteRepository incidenteRepository,
            UsuarioRepository usuarioRepository,
            AnalisisRiesgoService analisisRiesgoService) {

        this.incidenteRepository = incidenteRepository;
        this.usuarioRepository = usuarioRepository;
        this.analisisRiesgoService = analisisRiesgoService;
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
                    "El token no contiene un identificador de usuario válido.");
        }

        return ((Number) idUsuario).intValue();
    }

    private boolean esAdministrador() {

        String rol = obtenerTokenAutenticado().getClaimAsString("rol");

        return "ADMIN".equals(rol);
    }

    private Usuario obtenerUsuarioPorId(Integer idUsuario) {

        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe el usuario solicitado."));
    }

    public List<Incidente> listarIncidentes() {

        if (esAdministrador()) {
            return incidenteRepository.findAll();
        }

        return incidenteRepository.findAllByUsuario_IdUsuario(
                obtenerIdUsuarioAutenticado());
    }

    public Optional<Incidente> buscarIncidentePorId(Integer id) {

        if (esAdministrador()) {
            return incidenteRepository.findById(id);
        }

        return incidenteRepository.findByIdIncidenteAndUsuario_IdUsuario(
                id, obtenerIdUsuarioAutenticado());
    }

    @Transactional
    public Incidente guardarIncidente(Incidente incidente) {

        if (esAdministrador()) {

            if (incidente.getUsuario() != null) {

                Integer idUsuario =
                        incidente.getUsuario().getIdUsuario();

                if (idUsuario == null) {
                    throw new IllegalArgumentException(
                            "El usuario debe tener un identificador.");
                }

                incidente.setUsuario(obtenerUsuarioPorId(idUsuario));
            }

        } else {

            Usuario usuarioAutenticado = obtenerUsuarioPorId(
                    obtenerIdUsuarioAutenticado());

            incidente.setUsuario(usuarioAutenticado);
        }

        Incidente incidenteGuardado =
                incidenteRepository.save(incidente);

        analisisRiesgoService.analizarIncidente(
                incidenteGuardado.getIdIncidente());

        return incidenteGuardado;
    }

    @Transactional
    public Incidente actualizarIncidente(
            Integer id, Incidente incidente) {

        Optional<Incidente> incidenteExistente =
                buscarIncidentePorId(id);

        if (incidenteExistente.isEmpty()) {
            return null;
        }

        Incidente incidenteActual = incidenteExistente.get();

        incidenteActual.setTitulo(incidente.getTitulo());
        incidenteActual.setDescripcion(incidente.getDescripcion());
        incidenteActual.setTipoIncidente(incidente.getTipoIncidente());
        incidenteActual.setOrigen(incidente.getOrigen());
        incidenteActual.setEstado(incidente.getEstado());

        if (esAdministrador()) {

            if (incidente.getUsuario() == null) {

                incidenteActual.setUsuario(null);

            } else {

                Integer idUsuario =
                        incidente.getUsuario().getIdUsuario();

                if (idUsuario == null) {
                    throw new IllegalArgumentException(
                            "El usuario debe tener un identificador.");
                }

                incidenteActual.setUsuario(
                        obtenerUsuarioPorId(idUsuario));
            }
        }

        return incidenteRepository.save(incidenteActual);
    }

    @Transactional
    public boolean eliminarIncidente(Integer id) {

        Optional<Incidente> incidente = buscarIncidentePorId(id);

        if (incidente.isEmpty()) {
            return false;
        }

        incidenteRepository.delete(incidente.get());

        return true;
    }
}