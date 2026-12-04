package com.example.escuela.services.calificaciones;

import com.example.escuela.dto.Calificacion.CalificacionRequest;
import com.example.escuela.dto.Calificacion.CalificacionResponse;
import com.example.escuela.entities.Calificacion;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.mappers.CalificacionMapper;
import com.example.escuela.repositories.CalificacionRepository;
import com.example.escuela.repositories.InscripcionRepository;
import com.example.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CalificacionServiceImpl implements CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final InscripcionRepository inscripcionRepository;
    private final CalificacionMapper calificacionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CalificacionResponse> listar() {

        log.info("Listando todas las calificaciones");

        return calificacionRepository.findAll().stream()
                .map(calificacionMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CalificacionResponse obtenerPorId(Long id) {

        return calificacionMapper.entidadAResponse(
                obtenerCalificacion(id));
    }

    @Override
    public CalificacionResponse registrar(CalificacionRequest request) {

        log.info("Registrando nueva calificación...");

        Inscripcion inscripcion = obtenerInscripcion(request.idInscripcion());

        validarDatosUnicos(request);

        Calificacion calificacion = calificacionMapper.requestAEntidad(
                request, inscripcion);

        calificacionRepository.saveAndFlush(calificacion);

        log.info("Nueva calificación con id: {} registrada",
                calificacion.getId());

        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public CalificacionResponse actualizar(CalificacionRequest request, Long id) {

        Calificacion calificacion = obtenerCalificacion(id);

        validarInscripcion(calificacion, request);

        log.info("Actualizando calificación con id: {}", id);

        calificacion.actualizar(request.calificacion());

        calificacionRepository.saveAndFlush(calificacion);

        log.info("Datos de la calificación con id: {} actualizados", id);

        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public void eliminar(Long id) {

        Calificacion calificacion = obtenerCalificacion(id);

        log.info("Eliminando calificación con id: {}", id);

        calificacionRepository.delete(calificacion);
        calificacionRepository.flush();

        log.info("Calificación con id: {} eliminada", id);
    }

    private Calificacion obtenerCalificacion(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                calificacionRepository, id, Calificacion.class);
    }

    private Inscripcion obtenerInscripcion(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                inscripcionRepository, id, Inscripcion.class);
    }

    private void validarDatosUnicos(CalificacionRequest request) {

        if (calificacionRepository.existsByInscripcionId(
                request.idInscripcion())) {

            throw new ConflictoException(
                    "La inscripción ya tiene una calificación registrada");
        }
    }

    private void validarInscripcion(Calificacion calificacion,
                                    CalificacionRequest request) {

        if (!calificacion.getInscripcion().getId()
                .equals(request.idInscripcion())) {

            throw new DatoInvalidoException(
                    "No se puede modificar la inscripción asociada " +
                            "a la calificación");
        }
    }
}