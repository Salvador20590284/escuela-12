package com.example.escuela.Entities;

import com.example.escuela.entities.Maestro;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaestroTest {

    // CREATE

    @Test
    void create_datosValidos_retornaMaestroConDatosSinEspacios() {

        // Arrange
        String nombre = " Juan ";
        String apellidoPaterno = " Garcia ";
        String apellidoMaterno = " Lopez ";
        String email = "JUAN@CORREO.COM";
        String telefono = "4271234567";

        // Act
        Maestro maestro = Maestro.create(
                nombre, apellidoPaterno, apellidoMaterno,
                email, telefono);

        // Assert
        assertEquals("Juan", maestro.getNombre());
        assertEquals("Garcia", maestro.getApellidoPaterno());
        assertEquals("Lopez", maestro.getApellidoMaterno());
        assertEquals("juan@correo.com", maestro.getEmail());
        assertEquals("4271234567", maestro.getTelefono());
    }

    @Test
    void create_emailVacio_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "Juan";
        String apellidoPaterno = "Garcia";
        String apellidoMaterno = "Lopez";
        String email = "";
        String telefono = "4271234567";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Maestro.create(
                        nombre, apellidoPaterno, apellidoMaterno,
                        email, telefono));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCampos() {

        // Arrange
        Maestro maestro = Maestro.create(
                "Juan",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");

        // Act
        maestro.actualizar(
                " Pedro ",
                " Hernandez ",
                " Ramirez ",
                "PEDRO@CORREO.COM",
                "4279876543");

        // Assert
        assertEquals("Pedro", maestro.getNombre());
        assertEquals("Hernandez", maestro.getApellidoPaterno());
        assertEquals("Ramirez", maestro.getApellidoMaterno());
        assertEquals("pedro@correo.com", maestro.getEmail());
        assertEquals("4279876543", maestro.getTelefono());
    }

    @Test
    void actualizar_telefonoInvalido_lanzaDatoInvalidoException() {

        // Arrange
        Maestro maestro = Maestro.create(
                "Juan",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> maestro.actualizar(
                        "Pedro",
                        "Hernandez",
                        "Ramirez",
                        "pedro@correo.com",
                        "12345"));
    }

    @Test
    void obtenerNombreCompleto_datosValidos_retornaNombreCompleto() {

        // Arrange
        Maestro maestro = Maestro.create(
                "Juan",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");

        // Act
        String resultado = maestro.obtenerNombreCompleto();

        // Assert
        assertEquals("Juan Garcia Lopez", resultado);
    }
}