package com.example.escuela.controllers;

import com.example.escuela.dto.Aula.AulaRequest;
import com.example.escuela.dto.Aula.AulaResponse;
import com.example.escuela.services.aulas.AulaServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aulas")
@Tag(name = "API Aulas", description = "Métodos para la gestión de aulas")
public class AulaController extends
        CrudController<AulaRequest, AulaResponse, AulaServices> {

    public AulaController(AulaServices service) {
        super(service);
    }
}