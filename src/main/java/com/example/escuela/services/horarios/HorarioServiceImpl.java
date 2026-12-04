package com.example.escuela.services.horarios;

import com.example.escuela.dto.Horario.HorarioRequest;
import com.example.escuela.dto.Horario.HorarioResponse;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Horario;
import com.example.escuela.enums.DiaSemana;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.mappers.HorarioMapper;
import com.example.escuela.repositories.GrupoRepository;
import com.example.escuela.repositories.HorarioRepository;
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
public class HorarioServiceImpl implements HorarioService {

    private final HorarioRepository horarioRepository;
    private final GrupoRepository grupoRepository;

    private final HorarioMapper horarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioResponse> listar() {

        log.info("Listando todos los horarios");

        return horarioRepository.findAll().stream()
                .map(horarioMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioResponse obtenerPorId(Long id) {

        return horarioMapper.entidadAResponse(obtenerHorario(id));
    }

    @Override
    public HorarioResponse registrar(HorarioRequest request) {

        log.info("Registrando nuevo horario...");

        Grupo grupo = obtenerGrupo(request.idGrupo());

        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(
                request.dia());

        Horario horario = horarioMapper.requestAEntidad(
                request, grupo, dia);

        validarTraslapes(grupo, dia, request, null);

        horarioRepository.saveAndFlush(horario);

        log.info("Nuevo horario con id: {} registrado", horario.getId());

        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public HorarioResponse actualizar(HorarioRequest request, Long id) {

        Horario horario = obtenerHorario(id);

        Grupo grupo = obtenerGrupo(request.idGrupo());

        DiaSemana dia = DiaSemana.obtenerDiaSemanaPorDescripcion(
                request.dia());

        Horario.validarDatos(
                grupo,
                dia,
                request.horaInicio(),
                request.horaFin());

        validarTraslapes(grupo, dia, request, id);

        log.info("Actualizando horario con id: {}", id);

        horario.actualizar(
                grupo,
                dia,
                request.horaInicio(),
                request.horaFin());

        horarioRepository.saveAndFlush(horario);

        log.info("Datos del horario con id: {} actualizados", id);

        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public void eliminar(Long id) {

        Horario horario = obtenerHorario(id);

        log.info("Eliminando horario con id: {}", id);

        horarioRepository.delete(horario);
        horarioRepository.flush();

        log.info("Horario con id: {} eliminado", id);
    }

    private Horario obtenerHorario(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                horarioRepository, id, Horario.class);
    }

    private Grupo obtenerGrupo(Long id) {

        return ServiceUtils.obtenerEntidadOException(
                grupoRepository, id, Grupo.class);
    }

    private void validarTraslapes(Grupo grupo,
                                  DiaSemana dia,
                                  HorarioRequest request,
                                  Long id) {

        if (horarioRepository.existeTraslapePorGrupo(
                grupo.getId(),
                dia,
                request.horaInicio(),
                request.horaFin(),
                id)) {

            throw new ConflictoException(
                    "El horario se traslapa con otro horario del mismo grupo");
        }

        if (horarioRepository.existeTraslapePorAula(
                grupo.getAula().getId(),
                grupo.getPeriodo(),
                grupo.getId(),
                dia,
                request.horaInicio(),
                request.horaFin(),
                id)) {

            throw new ConflictoException(
                    "El horario se traslapa con otro horario de la misma aula");
        }
    }
}