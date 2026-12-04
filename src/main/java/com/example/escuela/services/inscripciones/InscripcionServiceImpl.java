package com.example.escuela.services.inscripciones;

import com.example.escuela.dto.Inscripcion.InscripcionRequest;
import com.example.escuela.dto.Inscripcion.InscripcionResponse;
import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.mappers.InscripcionMapper;
import com.example.escuela.repositories.AlumnoRepository;
import com.example.escuela.repositories.GrupoRepository;
import com.example.escuela.repositories.InscripcionRepository;
import com.example.escuela.repositories.CalificacionRepository;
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
public class InscripcionServiceImpl implements InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;
    private final CalificacionRepository calificacionRepository;

    private final InscripcionMapper inscripcionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionResponse> listar() {

        log.info("Listando todas las inscripciones");

        return inscripcionRepository.findAll().stream()
                .map(inscripcionMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InscripcionResponse obtenerPorId(Long id) {

        return inscripcionMapper.entidadAResponse(obtenerInscripcion(id));
    }

    @Override
    public InscripcionResponse registrar(InscripcionRequest request) {

        log.info("Registrando nueva inscripción...");

        Alumno alumno = obtenerAlumno(request.idAlumno());
        Grupo grupo = obtenerGrupo(request.idGrupo());

        validarDatosUnicos(request);

        Inscripcion inscripcion = inscripcionMapper.requestAEntidad(
                request, alumno, grupo);

        inscripcionRepository.saveAndFlush(inscripcion);

        log.info("Nueva inscripción con id: {} registrada",
                inscripcion.getId());

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public InscripcionResponse actualizar(InscripcionRequest request, Long id) {

        Inscripcion inscripcion = obtenerInscripcion(id);

        Alumno alumno = obtenerAlumno(request.idAlumno());
        Grupo grupo = obtenerGrupo(request.idGrupo());

        validarCambiosUnicos(request, id);

        log.info("Actualizando inscripción con id: {}", id);

        inscripcion.actualizar(alumno, grupo);

        inscripcionRepository.saveAndFlush(inscripcion);

        log.info("Datos de la inscripción con id: {} actualizados", id);

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public void eliminar(Long id) {

        Inscripcion inscripcion = obtenerInscripcion(id);

        log.info("Eliminando inscripción con id: {}", id);

        if (calificacionRepository.existsByInscripcionId(id)) {

            throw new EntidadRelacionadaException(
                    "No se puede eliminar la inscripción ya que " +
                            "tiene una calificación asociada");
        }

        inscripcionRepository.delete(inscripcion);
        inscripcionRepository.flush();

        log.info("Inscripción con id: {} eliminada", id);
    }

    private Inscripcion obtenerInscripcion(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                inscripcionRepository, id, Inscripcion.class);
    }

    private Alumno obtenerAlumno(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                alumnoRepository, id, Alumno.class);
    }

    private Grupo obtenerGrupo(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                grupoRepository, id, Grupo.class);
    }

    private void validarDatosUnicos(InscripcionRequest request) {

        if (inscripcionRepository.existsByAlumnoIdAndGrupoId(
                request.idAlumno(),
                request.idGrupo())) {

            throw new ConflictoException(
                    "El alumno ya se encuentra inscrito en el grupo");
        }
    }

    private void validarCambiosUnicos(InscripcionRequest request, Long id) {

        if (inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(
                request.idAlumno(),
                request.idGrupo(),
                id)) {

            throw new ConflictoException(
                    "El alumno ya se encuentra inscrito en el grupo");
        }
    }
}