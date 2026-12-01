package com.example.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un horario")
public record DatosHorario(

        @Schema(description = "Día de la semana", example = "LUNES")
        String dia,

        @Schema(description = "Hora de inicio", example = "08:00")
        String horaInicio,

        @Schema(description = "Hora de fin", example = "10:00")
        String horaFin

) {}