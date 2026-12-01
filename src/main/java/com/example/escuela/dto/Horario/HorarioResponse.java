package com.example.escuela.dto.Horario;

import com.example.escuela.dto.datos.DatosGrupo;
import com.example.escuela.enums.DiaSemana;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un horario")
public record HorarioResponse(

        @Schema(description = "ID del horario", example = "1")
        Long id,

        @Schema(
                description = "Datos del grupo",
                example = """
                        {
                            "curso": {
                                "nombre": "Matemáticas I",
                                "descripcion": "Curso de cálculo integral",
                                "creditos": 5
                            },
                            "maestro": {
                                "nombre": "Juan",
                                "apellidoPaterno": "Pérez",
                                "apellidoMaterno": "García"
                            },
                            "aula": {
                                "nombre": "Aula 101",
                                "capacidad": 30
                            },
                            "periodo": "2026-02"
                        }
                        """
        )
        DatosGrupo grupo,

        @Schema(description = "Día de la semana", example = "LUNES")
        DiaSemana diaSemana,

        @Schema(description = "Hora de inicio en formato HH:mm",
                example = "08:00")
        String horaInicio,

        @Schema(description = "Hora de finalización en formato HH:mm",
                example = "10:00")
        String horaFin

) {}