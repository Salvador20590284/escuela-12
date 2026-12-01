package com.example.escuela.controllers;

import com.example.escuela.dto.Maestro.MaestroRequest;
import com.example.escuela.dto.Maestro.MaestroResponse;
import com.example.escuela.services.maestros.MaestroService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/maestros")
@Tag(name = "API Maestros", description = "Metodos para gestion de maestros")
public class MaestroController extends CrudController<MaestroRequest, MaestroResponse, MaestroService>{

    public MaestroController(MaestroService service){
        super(service);
    }
}
