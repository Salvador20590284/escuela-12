package com.example.escuela.mappers;

import com.example.escuela.dto.Maestro.MaestroRequest;
import com.example.escuela.dto.Maestro.MaestroResponse;
import com.example.escuela.dto.datos.DatosCurso;
import com.example.escuela.dto.datos.DatosMaestro;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Maestro;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MaestroMapper implements
        CommonMapper<MaestroRequest, MaestroResponse, Maestro> {

    private final CursoMapper cursoMapper;

    @Override
    public Maestro requestAEntidad(MaestroRequest request) {

        return request == null
                ? null
                : Maestro.create(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono());
    }

    @Override
    public MaestroResponse entidadAResponse(Maestro maestro) {

        return maestro == null
                ? null
                : new MaestroResponse(
                maestro.getId(),
                maestro.obtenerNombreCompleto(),
                maestro.getEmail(),
                maestro.getTelefono(),
                entidadADatosCurso(maestro));
    }

    public List<DatosCurso> entidadADatosCurso(Maestro maestro) {

        return maestro == null
                ? List.of()
                : maestro.getGrupos().stream()
                .map(Grupo::getCurso)
                .map(cursoMapper::entidadADatosCurso)
                .distinct()
                .toList();
    }

    public DatosMaestro entidadADatosMaestro(Maestro maestro) {

        return maestro == null
                ? null
                : new DatosMaestro(
                maestro.obtenerNombreCompleto(),
                maestro.getEmail(),
                maestro.getTelefono());
    }
}