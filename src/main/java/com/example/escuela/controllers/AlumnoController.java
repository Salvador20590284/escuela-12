package com.example.escuela.controllers;

import com.example.escuela.dto.Alumno.AlumnoRequest;
import com.example.escuela.dto.Alumno.AlumnoResponse;
import com.example.escuela.services.alumnos.AlumnoServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/alumnos")
@Tag(name = "API Alumnos", description = "Metodos para la gestion de alumnos")
public class AlumnoController extends CrudController<AlumnoRequest, AlumnoResponse, AlumnoServices>{
    public AlumnoController(AlumnoServices service){
        super(service);
    }
}
