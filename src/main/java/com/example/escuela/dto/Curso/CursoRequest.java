package com.example.escuela.dto.Curso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para registrar o actualizar un curso")
public record CursoRequest(

        @Schema(description = "Nombre único del curso",
                example = "Programación Orientada a Objetos")
        @NotBlank(message = "El nombre del curso es requerido")
        @Size(min = 3, max = 100,
                message = "El nombre debe contener entre 3 y 100 caracteres")
        String nombre,

        @Schema(description = "Descripción del curso",
                example = "Introducción a los principios de programación orientada a objetos")
        @Size(max = 200,
                message = "La descripción no puede superar los 200 caracteres")
        String descripcion,

        @Schema(description = "Número de créditos del curso", example = "5")
        @NotNull(message = "Los créditos son requeridos")
        @Min(value = 1, message = "Los créditos deben ser como mínimo 1")
        @Max(value = 99, message = "Los créditos deben ser como máximo 99")
        Integer creditos

) {}