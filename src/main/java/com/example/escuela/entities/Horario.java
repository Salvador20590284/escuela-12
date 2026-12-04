package com.example.escuela.entities;

import com.example.escuela.enums.DiaSemana;
import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "HORARIOS")
@NoArgsConstructor
@AllArgsConstructor
@Getter @Builder
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HORARIO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA", length = 15, nullable = false)
    private DiaSemana diaSemana;

    @Column(name = "HORA_INICIO", length = 5, nullable = false)
    private String horaInicio;

    @Column(name = "HORA_FIN", length = 5, nullable = false)
    private String horaFin;


    public static Horario create(Grupo grupo, DiaSemana dia,
                                 String horaInicio, String horaFin) {

        validarDatos(grupo, dia, horaInicio, horaFin);

        return Horario.builder()
                .grupo(grupo)
                .diaSemana(dia)
                .horaInicio(horaInicio)
                .horaFin(horaFin)
                .build();
    }

    public void actualizar(Grupo grupo, DiaSemana dia, String horaInicio, String horaFin) {

        validarDatos(grupo, dia, horaInicio, horaFin);

        this.grupo = grupo;
        this.diaSemana = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public static void validarDatos(Grupo grupo,
                                     DiaSemana dia,
                                     String horaInicio,
                                     String horaFin) {

        if (grupo == null) {
            throw new DatoInvalidoException("Grupo requerido");
        }

        if (dia == null) {
            throw new DatoInvalidoException("Día requerido");
        }

        StringCustomUtils.validarFormatoHora(horaInicio,
                "La hora de inicio debe tener el formato HH:mm");

        StringCustomUtils.validarFormatoHora(horaFin,
                "La hora de finalización debe tener el formato HH:mm");

        LocalTime inicio = LocalTime.parse(horaInicio);
        LocalTime fin = LocalTime.parse(horaFin);

        if (!fin.isAfter(inicio)) {
            throw new DatoInvalidoException(
                    "La hora de finalización debe ser posterior a la de inicio");
        }
    }

    public String obtenerHorario() {

        return diaSemana.getDescripcion()
                + " " + horaInicio
                + " - " + horaFin;
    }




}