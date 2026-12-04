package com.example.escuela.services.inscripciones;

import com.example.escuela.dto.Inscripcion.InscripcionRequest;
import com.example.escuela.dto.Inscripcion.InscripcionResponse;
import com.example.escuela.services.CrudService;

public interface InscripcionService extends
        CrudService<InscripcionRequest, InscripcionResponse> {
}