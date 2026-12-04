package com.example.escuela.dto.Aula;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos para registrar o actualizar un aula")
public record AulaRequest(

        @Schema(description = "Nombre único del aula", example = "Aula 101")
        @NotBlank(message = "El nombre es requerido")
        String nombre,

        @Schema(description = "Capacidad máxima de alumnos", example = "30")
        @NotNull(message = "La capacidad es requerida")
        @Positive(message = "La capacidad debe ser positiva")
        Integer capacidad

) {}
