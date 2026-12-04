package com.example.escuela.Entities;

import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrupoTest {

    // CREATE

    @Test
    void create_datosValidos_retornaGrupo() {

        // Arrange
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();
        String periodo = "2026-01";

        // Act
        Grupo grupo = Grupo.create(
                curso, maestro, aula, periodo);

        // Assert
        assertSame(curso, grupo.getCurso());
        assertSame(maestro, grupo.getMaestro());
        assertSame(aula, grupo.getAula());
        assertEquals("2026-01", grupo.getPeriodo());
    }

    @Test
    void create_periodoInvalido_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();
        String periodo = "2026-13";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.create(
                        curso, maestro, aula, periodo));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCampos() {

        // Arrange
        Grupo grupo = Grupo.create(
                crearCurso(),
                crearMaestro(),
                crearAula(),
                "2026-01");

        Curso nuevoCurso = Curso.create(
                "Bases de Datos",
                "Fundamentos de SQL",
                6);

        Maestro nuevoMaestro = Maestro.create(
                "Pedro",
                "Hernandez",
                "Ramirez",
                "pedro@correo.com",
                "4279876543");

        Aula nuevaAula = Aula.create("Aula 102", 40);

        // Act
        grupo.actualizar(
                nuevoCurso,
                nuevoMaestro,
                nuevaAula,
                "2026-02");

        // Assert
        assertSame(nuevoCurso, grupo.getCurso());
        assertSame(nuevoMaestro, grupo.getMaestro());
        assertSame(nuevaAula, grupo.getAula());
        assertEquals("2026-02", grupo.getPeriodo());
    }

    @Test
    void actualizar_periodoInvalido_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();

        Grupo grupo = Grupo.create(
                curso, maestro, aula, "2026-01");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar(
                        curso, maestro, aula, "2026-00"));
    }

    @Test
    void create_cursoNulo_lanzaDatoInvalidoException() {

        // Arrange
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.create(
                        null, maestro, aula, "2026-01"));
    }

    @Test
    void create_maestroNulo_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.create(
                        curso, null, aula, "2026-01"));
    }

    @Test
    void create_aulaNula_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.create(
                        curso, maestro, null, "2026-01"));
    }

    @Test
    void create_periodoVacio_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = crearCurso();
        Maestro maestro = crearMaestro();
        Aula aula = crearAula();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.create(
                        curso, maestro, aula, ""));
    }

    // METODOS AUXILIARES

    private Curso crearCurso() {
        return Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);
    }

    private Maestro crearMaestro() {
        return Maestro.create(
                "Juan",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");
    }

    private Aula crearAula() {
        return Aula.create("Aula 101", 30);
    }


}