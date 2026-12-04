package com.example.escuela.services.aulas;

import com.example.escuela.dto.Aula.AulaRequest;
import com.example.escuela.dto.Aula.AulaResponse;
import com.example.escuela.entities.Aula;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.mappers.AulaMapper;
import com.example.escuela.repositories.AulaRepository;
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
public class AulaServiceImpl implements AulaServices {

    private final AulaRepository aulaRepository;
    private final AulaMapper aulaMapper;
    private final GrupoRepository grupoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AulaResponse> listar() {

        log.info("Listando todas las aulas");

        return aulaRepository.findAll().stream()
                .map(aulaMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AulaResponse obtenerPorId(Long id) {

        return aulaMapper.entidadAResponse(obtenerAula(id));
    }

    @Override
    public AulaResponse registrar(AulaRequest request) {

        log.info("Registrando nueva aula...");

        String nombre = request.nombre().trim();

        validarDatosUnicos(nombre);

        Aula aula = aulaMapper.requestAEntidad(
                new AulaRequest(nombre, request.capacidad()));

        aulaRepository.saveAndFlush(aula);

        log.info("Nueva aula {} registrada", aula.getNombre());

        return aulaMapper.entidadAResponse(aula);
    }

    @Override
    public AulaResponse actualizar(AulaRequest request, Long id) {

        Aula aula = obtenerAula(id);

        String nombre = request.nombre().trim();

        validarCambiosUnicos(nombre, id);

        log.info("Actualizando aula con id: {}", id);

        aula.actualizar(
                nombre,
                request.capacidad());

        aulaRepository.saveAndFlush(aula);

        log.info("Datos del aula {} actualizados", aula.getNombre());

        return aulaMapper.entidadAResponse(aula);
    }

    @Override
    public void eliminar(Long id) {

        Aula aula = obtenerAula(id);

        log.info("Eliminando aula con id: {}", id);

        if (grupoRepository.existsByAulaId(id)) {
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el aula ya que " +
                            "tiene grupos asignados");
        }

        aulaRepository.delete(aula);
        aulaRepository.flush();

        log.info("Aula {} eliminada", aula.getNombre());
    }

    private Aula obtenerAula(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                aulaRepository, id, Aula.class);
    }

    private void validarDatosUnicos(String nombre) {

        if (aulaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException(
                    "Ya existe un aula con el nombre: " + nombre);
        }
    }

    private void validarCambiosUnicos(String nombre, Long id) {

        if (aulaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException(
                    "Ya existe un aula con el nombre: " + nombre);
        }
    }
}