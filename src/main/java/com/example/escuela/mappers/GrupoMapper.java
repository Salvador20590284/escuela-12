package com.example.escuela.mappers;

import com.example.escuela.dto.Grupo.GrupoRequest;
import com.example.escuela.dto.Grupo.GrupoResponse;
import com.example.escuela.dto.datos.DatosAula;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.dto.datos.DatosGrupo;
import com.example.escuela.dto.datos.DatosHorario;
import com.example.escuela.dto.datos.DatosMaestro;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Maestro;
import org.springframework.stereotype.Component;

@Component
public class GrupoMapper implements
        ResponseMapper<GrupoResponse, Grupo> {

    public Grupo requestAEntidad(
            GrupoRequest request,
            Curso curso,
            Maestro maestro,
            Aula aula) {

        return request == null
                ? null
                : Grupo.create(
                curso,
                maestro,
                aula,
                request.periodo());
    }

    @Override
    public GrupoResponse entidadAResponse(Grupo grupo) {

        if (grupo == null) {
            return null;
        }

        DatosGrupo datos = entidadADatos(grupo);

        return new GrupoResponse(
                grupo.getId(),
                datos.curso(),
                datos.maestro(),
                datos.aula(),
                datos.periodo(),
                grupo.getHorarios().stream()
                        .map(horario -> new DatosHorario(
                                horario.getDiaSemana().toString(),
                                horario.getHoraInicio().toString(),
                                horario.getHoraFin().toString()))
                        .toList());
    }

    public DatosGrupo entidadADatos(Grupo grupo) {

        return grupo == null
                ? null
                : new DatosGrupo(
                new DatosCurso(
                        grupo.getCurso().getNombre(),
                        grupo.getCurso().getDescripcion(),
                        grupo.getCurso().getCreditos()),

                new DatosMaestro(
                        grupo.getMaestro().getNombre(),
                        grupo.getMaestro().getApellidoPaterno(),
                        grupo.getMaestro().getApellidoMaterno()),

                new DatosAula(
                        grupo.getAula().getNombre(),
                        grupo.getAula().getCapacidad()),

                grupo.getPeriodo());
    }
}