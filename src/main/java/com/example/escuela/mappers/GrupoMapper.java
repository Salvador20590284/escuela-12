package com.example.escuela.mappers;

import com.example.escuela.dto.Grupo.GrupoRequest;
import com.example.escuela.dto.Grupo.GrupoResponse;
import com.example.escuela.dto.datos.DatosGrupo;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Horario;
import com.example.escuela.entities.Maestro;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GrupoMapper implements
        ResponseMapper<GrupoResponse, Grupo> {

    private final CursoMapper cursoMapper;
    private final MaestroMapper maestroMapper;
    private final AulaMapper aulaMapper;

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    public Grupo requestAEntidad(GrupoRequest request,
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

        if (grupo == null) return null;

        DatosGrupo datos = entidadADatos(grupo);

        return new GrupoResponse(
                grupo.getId(),
                datos.curso(),
                datos.maestro(),
                datos.aula(),
                entidadAHorarios(grupo),
                datos.periodo());
    }

    public DatosGrupo entidadADatos(Grupo grupo) {

        return grupo == null
                ? null
                : new DatosGrupo(
                cursoMapper.entidadADatosCurso(grupo.getCurso()),
                maestroMapper.entidadADatosMaestro(grupo.getMaestro()),
                aulaMapper.entidadADatosAula(grupo.getAula()),
                grupo.getPeriodo());
    }

    private List<String> entidadAHorarios(Grupo grupo) {

        return grupo.getHorarios().stream()
                .map(Horario::obtenerHorario)
                .toList();
    }


    public DatosGrupoResumen entidadADatosGrupoResumen(Grupo grupo) {

        return grupo == null
                ? null
                : new DatosGrupoResumen(
                grupo.getCurso().getNombre(),
                grupo.getMaestro().obtenerNombreCompleto(),
                grupo.getAula().getNombre(),
                grupo.getPeriodo());
    }
}