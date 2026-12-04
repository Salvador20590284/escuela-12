package com.example.escuela.Entities;

import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InscripcionTest {

    // CREATE

    @Test
    void create_datosValidos_retornaInscripcionConFechaActual() {

        // Arrange
        Alumno alumno = crearAlumno();
        Grupo grupo = crearGrupo();

        // Act
        Inscripcion inscripcion = Inscripcion.create(alumno, grupo);

        // Assert
        assertSame(alumno, inscripcion.getAlumno());
        assertSame(grupo, inscripcion.getGrupo());
        assertEquals(LocalDate.now(), inscripcion.getFechaInscripcion());
    }

    @Test
    void create_alumnoNulo_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Inscripcion.create(null, grupo));
    }

    @Test
    void create_grupoNulo_lanzaDatoInvalidoException() {

        // Arrange
        Alumno alumno = crearAlumno();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Inscripcion.create(alumno, null));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCampos() {

        // Arrange
        Inscripcion inscripcion = Inscripcion.create(
                crearAlumno(), crearGrupo());

        Alumno nuevoAlumno = Alumno.crear(
                "Pedro", "Hernandez", "Ramirez");

        nuevoAlumno.asignarDatosAcademicos(
                "pedro@correo.com", "0987654321");

        Grupo nuevoGrupo = crearGrupo();

        // Act
        inscripcion.actualizar(nuevoAlumno, nuevoGrupo);

        // Assert
        assertSame(nuevoAlumno, inscripcion.getAlumno());
        assertSame(nuevoGrupo, inscripcion.getGrupo());
    }

    @Test
    void actualizar_alumnoNulo_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();

        Inscripcion inscripcion = Inscripcion.create(
                crearAlumno(), grupo);

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> inscripcion.actualizar(null, grupo));
    }

    @Test
    void actualizar_grupoNulo_lanzaDatoInvalidoException() {

        // Arrange
        Alumno alumno = crearAlumno();

        Inscripcion inscripcion = Inscripcion.create(
                alumno, crearGrupo());

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> inscripcion.actualizar(alumno, null));
    }

    @Test
    void actualizar_datosValidos_conservaFechaInscripcion() {

        // Arrange
        LocalDate fechaOriginal = LocalDate.of(2026, 1, 15);

        Inscripcion inscripcion = Inscripcion.builder()
                .alumno(crearAlumno())
                .grupo(crearGrupo())
                .fechaInscripcion(fechaOriginal)
                .build();

        Alumno nuevoAlumno = Alumno.crear(
                "Pedro", "Hernandez", "Ramirez");

        nuevoAlumno.asignarDatosAcademicos(
                "pedro@correo.com", "0987654321");

        Grupo nuevoGrupo = crearGrupo();

        // Act
        inscripcion.actualizar(nuevoAlumno, nuevoGrupo);

        // Assert
        assertEquals(fechaOriginal,
                inscripcion.getFechaInscripcion());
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
                "Juan",
                "Garcia",
                "Lopez",
                "maestro@correo.com",
                "4271234567");

        Aula aula = Aula.create("Aula 101", 30);

        return Grupo.create(
                curso, maestro, aula, "2026-01");
    }
}
