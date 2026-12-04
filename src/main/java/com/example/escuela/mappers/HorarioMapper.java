package com.example.escuela.mappers;

import com.example.escuela.dto.Horario.HorarioRequest;
import com.example.escuela.dto.Horario.HorarioResponse;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Horario;
import com.example.escuela.enums.DiaSemana;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HorarioMapper implements
        ResponseMapper<HorarioResponse, Horario> {

    private final GrupoMapper grupoMapper;

    public Horario requestAEntidad(HorarioRequest request,
                                   Grupo grupo,
                                   DiaSemana diaSemana) {

        return request == null
                ? null
                : Horario.create(
                grupo,
                diaSemana,
                request.horaInicio(),
                request.horaFin());
    }

    @Override
    public HorarioResponse entidadAResponse(Horario horario) {

        return horario == null
                ? null
                : new HorarioResponse(
                horario.getId(),
                grupoMapper.entidadADatosGrupoResumen(
                        horario.getGrupo()),
                horario.obtenerHorario());
    }
}