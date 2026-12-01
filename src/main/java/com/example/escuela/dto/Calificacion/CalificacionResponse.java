package com.example.escuela.dto.Calificacion;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Información de una calificación")
public record CalificacionResponse(

        @Schema(description = "ID de la calificación", example = "1")
        Long id,

        @Schema(description = "ID de la inscripción", example = "1")
        Long idInscripcion,

        @Schema(description = "Calificación obtenida", example = "9.5")
        BigDecimal calificacion,

        @Schema(description = "Fecha de registro de la calificación",
                example = "2026-11-29")
        LocalDate fechaRegistro

) {}