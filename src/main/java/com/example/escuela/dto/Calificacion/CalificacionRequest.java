package com.example.escuela.dto.Calificacion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Datos necesarios para registrar o actualizar una calificación")
public record CalificacionRequest(

        @Schema(description = "ID de la inscripción", example = "1")
        @NotNull(message = "El ID de la inscripción es requerido")
        @Positive(message = "El ID de la inscripción debe ser positivo")
        Long idInscripcion,

        @Schema(description = "Calificación del alumno entre 0 y 10, con máximo un decimal",
                example = "9.5")
        @NotNull(message = "La calificación es requerida")
        BigDecimal calificacion

) {}