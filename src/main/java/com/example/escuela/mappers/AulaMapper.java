package com.example.escuela.mappers;

import com.example.escuela.dto.Aula.AulaRequest;
import com.example.escuela.dto.Aula.AulaResponse;
import com.example.escuela.dto.datos.DatosAula;
import com.example.escuela.entities.Aula;
import org.springframework.stereotype.Component;

@Component
public class AulaMapper implements
        CommonMapper<AulaRequest, AulaResponse, Aula> {

    @Override
    public Aula requestAEntidad(AulaRequest request) {

        return request == null
                ? null
                : Aula.create(
                    request.nombre(),
                    request.capacidad());
    }

    @Override
    public AulaResponse entidadAResponse(Aula entidad) {

        return entidad == null
                ? null
                : new AulaResponse(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCapacidad());
    }

    public DatosAula entidadADatosAula(Aula entidad) {

        return entidad == null
                ? null
                : new DatosAula(
                entidad.getNombre(),
                entidad.getCapacidad());
    }
}