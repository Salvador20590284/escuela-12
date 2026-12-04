package com.example.escuela.Entities;

import com.example.escuela.entities.Aula;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AulaTest {

    // CREATE

    @Test
    void create_datosValidos_retornaAula() {

        // Arrange
        String nombre = "Aula 101";
        Integer capacidad = 30;

        // Act
        Aula aula = Aula.create(nombre, capacidad);

        // Assert
        assertEquals("Aula 101", aula.getNombre());
        assertEquals(30, aula.getCapacidad());
    }

    @Test
    void create_capacidadNoPositiva_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "Aula 101";
        Integer capacidad = 0;

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Aula.create(nombre, capacidad));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCampos() {

        // Arrange
        Aula aula = Aula.create("Aula 101", 30);

        // Act
        aula.actualizar("Aula 102", 40);

        // Assert
        assertEquals("Aula 102", aula.getNombre());
        assertEquals(40, aula.getCapacidad());
    }

    @Test
    void actualizar_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        Aula aula = Aula.create("Aula 101", 30);

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> aula.actualizar("", 40));
    }
}