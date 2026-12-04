package com.example.escuela.services.cursos;

import com.example.escuela.dto.Curso.CursoRequest;
import com.example.escuela.dto.Curso.CursoResponse;
import com.example.escuela.entities.Curso;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.mappers.CursoMapper;
import com.example.escuela.repositories.CursoRepository;
import com.example.escuela.repositories.GrupoRepository;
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
public class CursoServiceImpl implements CursoService {

    private final CursoRepository cursoRepository;
    private final GrupoRepository grupoRepository;
    private final CursoMapper cursoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {

        log.info("Listando todos los cursos");

        return cursoRepository.findAll().stream()
                .map(cursoMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursoResponse obtenerPorId(Long id) {
        return cursoMapper.entidadAResponse(obtenerCurso(id));
    }

    @Override
    public CursoResponse registrar(CursoRequest request) {

        log.info("Registrando nuevo curso...");

        request = normalizarRequest(request);

        validarDatosUnicos(request);

        Curso curso = cursoMapper.requestAEntidad(request);

        cursoRepository.saveAndFlush(curso);

        log.info("Nuevo curso {} registrado", curso.getNombre());

        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public CursoResponse actualizar(CursoRequest request, Long id) {

        Curso curso = obtenerCurso(id);

        request = normalizarRequest(request);

        validarCambiosUnicos(request, id);

        log.info("Actualizando curso con id: {}", id);

        curso.actualizar(
                request.nombre(),
                request.descripcion(),
                request.creditos());

        cursoRepository.saveAndFlush(curso);

        log.info("Datos del curso {} actualizados",
                curso.getNombre());

        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public void eliminar(Long id) {

        Curso curso = obtenerCurso(id);

        log.info("Eliminando curso con id: {}", id);

        if (grupoRepository.existsByCursoId(id)) {
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el curso ya que " +
                            "tiene grupos asignados");
        }

        cursoRepository.delete(curso);
        cursoRepository.flush();

        log.info("Curso {} eliminado", curso.getNombre());
    }

    private Curso obtenerCurso(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                cursoRepository, id, Curso.class);
    }

    private void validarDatosUnicos(CursoRequest request) {

        if (cursoRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw new ConflictoException(
                    "Ya existe un curso con el nombre: " +
                            request.nombre());
        }
    }

    private void validarCambiosUnicos(CursoRequest request, Long id) {

        if (cursoRepository.existsByNombreIgnoreCaseAndIdNot(
                request.nombre(), id)) {

            throw new ConflictoException(
                    "Ya existe un curso con el nombre: " +
                            request.nombre());
        }
    }

    private CursoRequest normalizarRequest(CursoRequest request) {

        return new CursoRequest(
                request.nombre().trim(),
                request.descripcion(),
                request.creditos());
    }
}