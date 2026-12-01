package com.example.escuela.mappers;

import com.example.escuela.dto.Calificacion.CalificacionRequest;
import com.example.escuela.dto.Calificacion.CalificacionResponse;
import com.example.escuela.entities.Calificacion;
import com.example.escuela.entities.Inscripcion;
import org.springframework.stereotype.Component;

@Component
public class CalificacionMapper implements
        ResponseMapper<CalificacionResponse, Calificacion> {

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
                calificacion.getInscripcion().getId(),
                calificacion.getCalificacion(),
                calificacion.getFechaRegistro());
    }
}