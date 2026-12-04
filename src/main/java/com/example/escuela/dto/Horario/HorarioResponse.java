package com.example.escuela.dto.Horario;

import com.example.escuela.dto.datos.DatosGrupoResumen;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un horario")
public record HorarioResponse(

        @Schema(description = "ID del horario", example = "1")
        Long id,

        @Schema(description = "Datos del grupo",
                example = """
                        {
                            "curso": "Matemáticas I",
                            "maestro": "Laura Martínez Martínez",
                            "aula": "Aula 101",
                            "periodo": "2026-01"
                        }
                        """)
        DatosGrupoResumen grupo,

        @Schema(description = "Horario del grupo",
                example = "Lunes 08:00 - 10:00")
        String horario

) {}