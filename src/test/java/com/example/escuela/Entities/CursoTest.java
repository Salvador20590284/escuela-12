package com.example.escuela.Entities;

import com.example.escuela.entities.Curso;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CursoTest {

    // CREATE

    @Test
    void create_datosValidos_retornaCurso() {

        // Arrange
        String nombre = "Programacion Java";
        String descripcion = "Fundamentos de Java";
        Integer creditos = 5;

        // Act
        Curso curso = Curso.create(nombre, descripcion, creditos);

        // Assert
        assertEquals("Programacion Java", curso.getNombre());
        assertEquals("Fundamentos de Java", curso.getDescripcion());
        assertEquals(5, curso.getCreditos());
    }

    @Test
    void create_creditosNoPositivos_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "Programacion Java";
        String descripcion = "Fundamentos de Java";
        Integer creditos = 0;

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Curso.create(nombre, descripcion, creditos));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCampos() {

        // Arrange
        Curso curso = Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        // Act
        curso.actualizar(
                "Bases de Datos",
                "Fundamentos de SQL",
                6);

        // Assert
        assertEquals("Bases de Datos", curso.getNombre());
        assertEquals("Fundamentos de SQL", curso.getDescripcion());
        assertEquals(6, curso.getCreditos());
    }

    @Test
    void actualizar_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        Curso curso = Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> curso.actualizar(
                        "",
                        "Fundamentos de SQL",
                        6));
    }

    @Test
    void create_descripcionMayorA200Caracteres_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "Programacion Java";
        String descripcion = "A".repeat(201);
        Integer creditos = 5;

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Curso.create(nombre, descripcion, creditos));
    }

    @Test
    void create_descripcionNula_retornaCurso() {

        // Arrange
        String nombre = "Programacion Java";
        String descripcion = null;
        Integer creditos = 5;

        // Act
        Curso curso = Curso.create(nombre, descripcion, creditos);

        // Assert
        assertNull(curso.getDescripcion());
    }
}