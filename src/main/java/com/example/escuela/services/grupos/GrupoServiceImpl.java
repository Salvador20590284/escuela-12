package com.example.escuela.services.grupos;

import com.example.escuela.dto.Grupo.GrupoRequest;
import com.example.escuela.dto.Grupo.GrupoResponse;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.mappers.GrupoMapper;
import com.example.escuela.repositories.*;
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
public class GrupoServiceImpl implements GrupoService {

    private final GrupoRepository grupoRepository;
    private final CursoRepository cursoRepository;
    private final MaestroRepository maestroRepository;
    private final AulaRepository aulaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final HorarioRepository horarioRepository;

    private final GrupoMapper grupoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<GrupoResponse> listar() {

        log.info("Listando todos los grupos");

        return grupoRepository.findAll().stream()
                .map(grupoMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoResponse obtenerPorId(Long id) {

        return grupoMapper.entidadAResponse(obtenerGrupo(id));
    }

    @Override
    public GrupoResponse registrar(GrupoRequest request) {

        log.info("Registrando nuevo grupo...");

        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        validarDatosUnicos(request);

        Grupo grupo = grupoMapper.requestAEntidad(
                request, curso, maestro, aula);

        grupoRepository.saveAndFlush(grupo);

        log.info("Nuevo grupo con id: {} registrado", grupo.getId());

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public GrupoResponse actualizar(GrupoRequest request, Long id) {

        Grupo grupo = obtenerGrupo(id);

        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        validarCambiosUnicos(request, id);

        log.info("Actualizando grupo con id: {}", id);

        grupo.actualizar(
                curso,
                maestro,
                aula,
                request.periodo());

        grupoRepository.saveAndFlush(grupo);

        log.info("Datos del grupo con id: {} actualizados", id);

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public void eliminar(Long id) {

        Grupo grupo = obtenerGrupo(id);

        log.info("Eliminando grupo con id: {}", id);

        if (inscripcionRepository.existsByGrupoId(id)
                || horarioRepository.existsByGrupoId(id)) {

            throw new EntidadRelacionadaException(
                    "No se puede eliminar el grupo ya que " +
                            "tiene inscripciones u horarios asignados");
        }

        grupoRepository.delete(grupo);
        grupoRepository.flush();

        log.info("Grupo con id: {} eliminado", id);
    }

    private Grupo obtenerGrupo(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                grupoRepository, id, Grupo.class);
    }

    private Curso obtenerCurso(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                cursoRepository, id, Curso.class);
    }

    private Maestro obtenerMaestro(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                maestroRepository, id, Maestro.class);
    }

    private Aula obtenerAula(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                aulaRepository, id, Aula.class);
    }

    private void validarDatosUnicos(GrupoRequest request) {

        if (grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                request.idCurso(),
                request.idMaestro(),
                request.idAula(),
                request.periodo())) {

            throw new ConflictoException(
                    "Ya existe un grupo con el mismo curso, " +
                            "maestro, aula y periodo");
        }
    }

    private void validarCambiosUnicos(GrupoRequest request, Long id) {

        if (grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                request.idCurso(),
                request.idMaestro(),
                request.idAula(),
                request.periodo(),
                id)) {

            throw new ConflictoException(
                    "Ya existe un grupo con el mismo curso, " +
                            "maestro, aula y periodo");
        }
    }
}