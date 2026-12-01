package com.example.escuela.dto.Curso;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un curso")
public record CursoResponse(

        @Schema(description = "ID del curso", example = "1")
        Long id,

        @Schema(description = "Nombre del curso", example = "Programación Orientada a Objetos")
        String nombre,

        @Schema(description = "Descripción del curso",
                example = "Introducción a los principios de programación orientada a objetos")
        String descripcion,

        @Schema(description = "Número de créditos del curso", example = "5")
        Integer creditos

) {}