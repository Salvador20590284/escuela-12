package com.example.escuela.mappers;

import com.example.escuela.dto.Curso.CursoRequest;
import com.example.escuela.dto.Curso.CursoResponse;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.entities.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoMapper implements
        CommonMapper<CursoRequest, CursoResponse, Curso> {

    @Override
    public Curso requestAEntidad(CursoRequest request) {

        return request == null
                ? null
                : Curso.create(
                request.nombre(),
                request.descripcion(),
                request.creditos());
    }

    @Override
    public CursoResponse entidadAResponse(Curso curso) {

        return curso == null
                ? null
                : new CursoResponse(
                curso.getId(),
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getCreditos());
    }

    public DatosCurso entidadADatosCurso(Curso curso) {

        return curso == null
                ? null
                : new DatosCurso(
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getCreditos());
    }
}