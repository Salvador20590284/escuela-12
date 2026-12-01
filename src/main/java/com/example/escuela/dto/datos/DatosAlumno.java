package com.example.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un alumno")
public record DatosAlumno(

        @Schema(description = "Nombre del alumno", example = "Juan")
        String nombre,

        @Schema(description = "Apellido paterno del alumno", example = "Pérez")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del alumno", example = "García")
        String apellidoMaterno,

        @Schema(description = "Matrícula del alumno", example = "20590284")
        String matricula

) {}