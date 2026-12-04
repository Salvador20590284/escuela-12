package com.example.escuela.mappers;

import com.example.escuela.dto.Calificacion.CalificacionRequest;
import com.example.escuela.dto.Calificacion.CalificacionResponse;
import com.example.escuela.entities.Calificacion;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CalificacionMapper implements
        ResponseMapper<CalificacionResponse, Calificacion> {

    private final InscripcionMapper inscripcionMapper;

    public Calificacion requestAEntidad(
            CalificacionRequest request, Inscripcion inscripcion) {

        return request == null
                ? null
                : Calificacion.create(
                inscripcion,
                request.calificacion());
    }

    @Override
    public CalificacionResponse entidadAResponse(Calificacion calificacion) {

        return calificacion == null
                ? null
                : new CalificacionResponse(
                calificacion.getId(),
                inscripcionMapper.entidadADatosInscripcion(
                        calificacion.getInscripcion()),
                calificacion.getCalificacion(),
                StringCustomUtils.localDateAString(
                        calificacion.getFechaRegistro()));
    }
}