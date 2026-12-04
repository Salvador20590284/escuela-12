package com.example.escuela.controllers;

import com.example.escuela.dto.Horario.HorarioRequest;
import com.example.escuela.dto.Horario.HorarioResponse;
import com.example.escuela.services.horarios.HorarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/horarios")
@Tag(name = "API Horarios", description = "Métodos para la gestión de horarios")
public class HorarioController extends
        CrudController<HorarioRequest, HorarioResponse, HorarioService> {

    public HorarioController(HorarioService service) {
        super(service);
    }
}