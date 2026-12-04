package com.example.escuela.controllers;

import com.example.escuela.dto.Inscripcion.InscripcionRequest;
import com.example.escuela.dto.Inscripcion.InscripcionResponse;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.services.inscripciones.InscripcionService;
import com.example.escuela.services.maestros.MaestroService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/API/inscripcion")
@Tag(name = "API Inscripciones", description = "Metodos para la gestion de Inscripciones")
public class InscripcionController extends CrudController<InscripcionRequest, InscripcionResponse, InscripcionService>{
    public InscripcionController(InscripcionService service){
        super(service);
    }
}
