package com.example.escuela.services.calificaciones;

import com.example.escuela.dto.Calificacion.CalificacionRequest;
import com.example.escuela.dto.Calificacion.CalificacionResponse;
import com.example.escuela.services.CrudService;

public interface CalificacionService extends
        CrudService<CalificacionRequest, CalificacionResponse> {
}