package com.example.escuela.Entities;

import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Calificacion;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CalificacionTest {

    // CREATE

    @Test
    void create_datosValidos_retornaCalificacion() {

        // Arrange
        Inscripcion inscripcion = crearInscripcion();
        BigDecimal valor = new BigDecimal("9.5");

        // Act
        Calificacion calificacion = Calificacion.create(
                inscripcion, valor);

        // Assert
        assertSame(inscripcion, calificacion.getInscripcion());
        assertEquals(new BigDecimal("9.5"),
                calificacion.getCalificacion());
        assertEquals(LocalDate.now(),
                calificacion.getFechaRegistro());
    }

    @Test
    void create_calificacionFueraDeRango_lanzaDatoInvalidoException() {

        // Arrange
        Inscripcion inscripcion = crearInscripcion();
        BigDecimal valor = new BigDecimal("10.1");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Calificacion.create(inscripcion, valor));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCalificacion() {

        // Arrange
        Calificacion calificacion = Calificacion.create(
                crearInscripcion(),
                new BigDecimal("8.5"));

        // Act
        calificacion.actualizar(new BigDecimal("9.5"));

        // Assert
        assertEquals(new BigDecimal("9.5"),
                calificacion.getCalificacion());
    }

    @Test
    void actualizar_calificacionConMasDeUnDecimal_lanzaDatoInvalidoException() {

        // Arrange
        Calificacion calificacion = Calificacion.create(
                crearInscripcion(),
                new BigDecimal("8.5"));

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> calificacion.actualizar(
                        new BigDecimal("9.55")));
    }


    @Test
    void create_inscripcionNula_lanzaDatoInvalidoException() {

        // Arrange
        BigDecimal valor = new BigDecimal("9.5");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Calificacion.create(null, valor));
    }

    @Test
    void create_calificacionNula_lanzaDatoInvalidoException() {

        // Arrange
        Inscripcion inscripcion = crearInscripcion();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Calificacion.create(inscripcion, null));
    }

    @Test
    void create_calificacionNegativa_lanzaDatoInvalidoException() {

        // Arrange
        Inscripcion inscripcion = crearInscripcion();
        BigDecimal valor = new BigDecimal("-0.1");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Calificacion.create(inscripcion, valor));
    }

    @Test
    void create_calificacionCero_retornaCalificacion() {

        // Arrange
        Inscripcion inscripcion = crearInscripcion();
        BigDecimal valor = new BigDecimal("0.0");

        // Act
        Calificacion calificacion = Calificacion.create(
                inscripcion, valor);

        // Assert
        assertEquals(valor, calificacion.getCalificacion());
    }

    @Test
    void create_calificacionDiez_retornaCalificacion() {

        // Arrange
        Inscripcion inscripcion = crearInscripcion();
        BigDecimal valor = new BigDecimal("10.0");

        // Act
        Calificacion calificacion = Calificacion.create(
                inscripcion, valor);

        // Assert
        assertEquals(valor, calificacion.getCalificacion());
    }

    @Test
    void actualizar_calificacionNula_lanzaDatoInvalidoException() {

        // Arrange
        Calificacion calificacion = Calificacion.create(
                crearInscripcion(),
                new BigDecimal("8.5"));

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> calificacion.actualizar(null));
    }

    @Test
    void actualizar_datosValidos_conservaFechaEInscripcion() {

        // Arrange
        Inscripcion inscripcion = crearInscripcion();
        LocalDate fechaOriginal = LocalDate.of(2026, 1, 15);

        Calificacion calificacion = Calificacion.builder()
                .inscripcion(inscripcion)
                .calificacion(new BigDecimal("8.5"))
                .fechaRegistro(fechaOriginal)
                .build();

        // Act
        calificacion.actualizar(new BigDecimal("9.5"));

        // Assert
        assertSame(inscripcion, calificacion.getInscripcion());
        assertEquals(fechaOriginal, calificacion.getFechaRegistro());
    }

    // METODOS AUXILIARES

    private Alumno crearAlumno() {

        Alumno alumno = Alumno.crear(
                "Juan", "Garcia", "Lopez");

        alumno.asignarDatosAcademicos(
                "juan@correo.com", "1234567890");

        return alumno;
    }

    private Grupo crearGrupo() {

        Curso curso = Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        Maestro maestro = Maestro.create(
                "Pedro",
                "Hernandez",
                "Ramirez",
                "pedro@correo.com",
                "4271234567");

        Aula aula = Aula.create("Aula 101", 30);

        return Grupo.create(
                curso, maestro, aula, "2026-01");
    }

    private Inscripcion crearInscripcion() {

        return Inscripcion.create(
                crearAlumno(), crearGrupo());
    }

}