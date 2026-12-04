package com.example.escuela.dto.Inscripcion;

import com.example.escuela.dto.datos.DatosAlumno;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Información de una inscripción")
public record InscripcionResponse(

        @Schema(description = "ID de la inscripción", example = "1")
        Long id,

        @Schema(description = "Datos del alumno inscrito",
                example = """
                        {
                            "nombre": "Juan Pérez López",
                            "matricula": "A2025001",
                            "email": "juan.perez@alumnos.com",
                            "fechaIngreso": "10/01/2025"
                        }
                        """)
        DatosAlumno alumno,

        @Schema(description = "Datos del grupo",
                example = """
                        {
                            "curso": "Matemáticas I",
                            "maestro": "Laura Martínez Martínez",
                            "aula": "Aula 101",
                            "periodo": "2025-01"
                        }
                        """)
        DatosGrupoResumen grupo,

        @Schema(description = "Calificación del alumno", nullable = true)
        BigDecimal calificacion,

        @Schema(description = "Fecha de inscripción",
                example = "11/02/2026")
        String fechaInscripcion

) {}