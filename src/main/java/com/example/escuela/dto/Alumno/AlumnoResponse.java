package com.example.escuela.dto.Alumno;

import com.example.escuela.dto.datos.DatosCalificacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Información de un alumno")
public record AlumnoResponse(

        @Schema(description = "ID del alumno", example = "1")
        Long id,

        @Schema(description = "Nombre completo del alumno",
                example = "Juan Pérez López")
        String nombre,

        @Schema(description = "Correo electrónico institucional",
                example = "juan.perez@alumnos.com")
        String email,

        @Schema(description = "Matrícula del alumno", example = "A202500001")
        String matricula,

        @Schema(description = "Fecha de ingreso del alumno",
                example = "10/01/2025")
        String fechaIngreso,

        @Schema(description = "Materias inscritas y sus calificaciones",
                example = """
                        [
                            {
                                "curso": "Matemáticas I",
                                "periodo": "2025-01",
                                "calificacion": null
                            },
                            {
                                "curso": "Bases de Datos",
                                "periodo": "2025-01",
                                "calificacion": 8
                            }
                        ]
                        """)
        List<DatosCalificacion> calificaciones,

        @Schema(description = "Promedio de las calificaciones",
                example = "8.00")
        BigDecimal promedio

) {}