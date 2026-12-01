package com.example.escuela.dto.Aula;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un aula")
public record AulaResponse(

        @Schema(description = "ID del aula", example = "1")
        Long id,

        @Schema(description = "Nombre único del aula", example = "Aula 101")
        String nombre,

        @Schema(description = "Capacidad máxima de alumnos", example = "30")
        Integer capacidad

) {}