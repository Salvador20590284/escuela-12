package com.example.escuela.entities;

import com.example.escuela.exceptions.DatoInvalidoException;
import com.example.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GRUPOS", uniqueConstraints = @UniqueConstraint(
        name = "GRUPO_CU_MA_AU_PE_UK",
        columnNames = {"ID_CURSO", "ID_MAESTRO", "ID_AULA", "PERIODO"}
))
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_GRUPO")
    private Long id;

    @Column(name = "PERIODO", length = 20, nullable = false)
    private String periodo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_CURSO", nullable = false)
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_MAESTRO", nullable = false)
    private Maestro maestro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_AULA", nullable = false)
    private Aula aula;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "grupo")
    @Builder.Default
    private List<Inscripcion> inscripciones = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "grupo")
    @Builder.Default
    private List<Horario> horarios = new ArrayList<>();

    public static Grupo create(Curso curso, Maestro maestro,
                               Aula aula, String periodo) {

        validarDatos(curso, maestro, aula, periodo);

        return Grupo.builder()
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo(periodo)
                .build();
    }

    public void actualizar(Curso curso, Maestro maestro,
                           Aula aula, String periodo) {

        validarDatos(curso, maestro, aula, periodo);

        this.curso = curso;
        this.maestro = maestro;
        this.aula = aula;
        this.periodo = periodo;
    }

    private static void validarDatos(Curso curso, Maestro maestro,
                                     Aula aula, String periodo) {

        if (curso == null) {
            throw new DatoInvalidoException("Curso requerido");
        }

        if (maestro == null) {
            throw new DatoInvalidoException("Maestro requerido");
        }

        if (aula == null) {
            throw new DatoInvalidoException("Aula requerida");
        }

        StringCustomUtils.validarNoVacio(periodo,
                "El periodo es requerido");

        if (!periodo.matches("^\\d{4}-(0[1-9]|1[0-2])$")) {
            throw new DatoInvalidoException(
                    "El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01");
        }
    }
}