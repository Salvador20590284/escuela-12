package com.example.escuela.dto.Maestro;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Datos necesarios para registrar o actualizar un maestro")
public record MaestroRequest(

        @Schema(description = "Nombre del maestro", example = "Juan")
        @NotBlank(message = "El nombre del maestro es requerido")
        String nombre,

        @Schema(description = "Apellido paterno del maestro", example = "Pérez")
        @NotBlank(message = "El apellido paterno es requerido")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del maestro", example = "García")
        @NotBlank(message = "El apellido materno es requerido")
        String apellidoMaterno,

        @Schema(description = "Correo electrónico único del maestro",
                example = "juan.perez@gmail.com")
        @NotBlank(message = "El correo electrónico es requerido")
        @Email(message = "El correo electrónico no tiene un formato válido")
        String email,

        @Schema(description = "Teléfono único del maestro de 10 dígitos",
                example = "4421234567")
        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "^[0-9]{10}$",
                message = "El teléfono debe contener exactamente 10 dígitos")
        String telefono

) {}