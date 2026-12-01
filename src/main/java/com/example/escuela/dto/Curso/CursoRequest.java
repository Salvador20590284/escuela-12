package com.example.escuela.dto.Curso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos necesarios para registrar o actualizar un curso")
public record CursoRequest(

        @Schema(description = "Nombre único del curso",
                example = "Programación Orientada a Objetos")
        @NotBlank(message = "El nombre del curso es requerido")
        String nombre,

        @Schema(description = "Descripción del curso",
                example = "Introducción a los principios de programación orientada a objetos")
        String descripcion,

        @Schema(description = "Número de créditos del curso", example = "5")
        @NotNull(message = "Los créditos son requeridos")
        @Positive(message = "Los créditos deben ser positivos")
        Integer creditos

) {}