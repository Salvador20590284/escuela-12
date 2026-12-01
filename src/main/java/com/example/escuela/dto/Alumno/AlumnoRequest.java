package com.example.escuela.dto.Alumno;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos necesarios para registrar o actualizar un alumno")
public record AlumnoRequest(

        @Schema(description = "Nombre del alumno", example = "Carlos")
        @NotBlank(message = "El nombre del alumno es requerido")
        String nombre,

        @Schema(description = "Apellido paterno del alumno", example = "González")
        @NotBlank(message = "El apellido paterno es requerido")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del alumno", example = "Ramírez")
        @NotBlank(message = "El apellido materno es requerido")
        String apellidoMaterno

) {}