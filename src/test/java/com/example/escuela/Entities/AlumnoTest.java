package com.example.escuela.Entities;

import com.example.escuela.entities.Alumno;
import com.example.escuela.entities.Calificacion;
import com.example.escuela.entities.Inscripcion;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AlumnoTest {

    //----------------- CREAR---------------//

    @Test
    void crear_datosValidos_retornaAlumnoConDatosSinEspacios() {

        // Arrange
        String nombre = " Juan ";
        String apellidoPaterno = " Garcia ";
        String apellidoMaterno = " Lopez ";

        // Act
        Alumno alumno = Alumno.crear(
                nombre, apellidoPaterno, apellidoMaterno);

        // Assert
        assertEquals("Juan", alumno.getNombre());
        assertEquals("Garcia", alumno.getApellidoPaterno());
        assertEquals("Lopez", alumno.getApellidoMaterno());
        assertEquals(LocalDate.now(), alumno.getFechaIngreso());
    }

    @Test
    void crear_nombreVacio_lanzaDatoInvalidoException() {

        // Arrange
        String nombre = "";
        String apellidoPaterno = "Garcia";
        String apellidoMaterno = "Lopez";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Alumno.crear(
                        nombre, apellidoPaterno, apellidoMaterno));
    }

    // CAMBIO EN DATOS

    @Test
    void cambioEnDatos_nombreDistinto_retornaTrue() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        // Act
        boolean resultado = alumno.cambioEnDatos(
                "Pedro", "Garcia", "Lopez");

        // Assert
        assertTrue(resultado);
    }

    @Test
    void cambioEnDatos_mismosDatos_retornaFalse() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        // Act
        boolean resultado = alumno.cambioEnDatos(
                "Juan", "Garcia", "Lopez");

        // Assert
        assertFalse(resultado);
    }

    @Test
    void cambioEnDatos_apellidoPaternoVacio_lanzaDatoInvalidoException() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> alumno.cambioEnDatos("Juan", "", "Lopez"));
    }

    // ASIGNAR DATOS ACADEMICOS

    @Test
    void asignarDatosAcademicos_datosValidos_asignaEmailEnMinusculasYMatriculaSinEspacios() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");
        String email = " JUAN@CORREO.COM ";
        String matricula = " 1234567890 ";

        // Act
        alumno.asignarDatosAcademicos(email, matricula);

        // Assert
        assertEquals("juan@correo.com", alumno.getEmail());
        assertEquals("1234567890", alumno.getMatricula());
    }

    @Test
    void asignarDatosAcademicos_matriculaDeLongitudDistintaA10_lanzaDatoInvalidoException() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");
        String email = "juan@correo.com";
        String matricula = "12345";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> alumno.asignarDatosAcademicos(email, matricula));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaDatosPersonalesYAcademicos() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        alumno.asignarDatosAcademicos(
                "juan@correo.com", "1234567890");

        // Act
        alumno.actualizar(
                " Pedro ",
                " Hernandez ",
                " Ramirez ",
                " PEDRO@CORREO.COM ",
                "0987654321");

        // Assert
        assertEquals("Pedro", alumno.getNombre());
        assertEquals("Hernandez", alumno.getApellidoPaterno());
        assertEquals("Ramirez", alumno.getApellidoMaterno());
        assertEquals("pedro@correo.com", alumno.getEmail());
        assertEquals("0987654321", alumno.getMatricula());
    }

    @Test
    void actualizar_emailVacio_lanzaDatoInvalidoException() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> alumno.actualizar(
                        "Pedro",
                        "Hernandez",
                        "Ramirez",
                        "",
                        "1234567890"));
    }

    // CALCULAR PROMEDIO

    @Test
    void calcularPromedio_conNulosYValores_ignoraNulos() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        alumno.getInscripciones().add(inscripcionConCalificacion(
                new BigDecimal("8.0")));

        alumno.getInscripciones().add(inscripcionConCalificacion(
                new BigDecimal("10.0")));

        alumno.getInscripciones().add(Inscripcion.builder().build());

        alumno.getInscripciones().add(inscripcionConCalificacion(null));

        // Act
        BigDecimal resultado = alumno.calcularPromedio();

        // Assert
        assertEquals(new BigDecimal("9.00"), resultado);
    }

    @Test
    void calcularPromedio_resultadoConDecimales_redondeaADosDecimalesHalfUp() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        alumno.getInscripciones().add(inscripcionConCalificacion(
                new BigDecimal("8.3")));

        alumno.getInscripciones().add(inscripcionConCalificacion(
                new BigDecimal("8.3")));

        alumno.getInscripciones().add(inscripcionConCalificacion(
                new BigDecimal("8.4")));

        // Act
        BigDecimal resultado = alumno.calcularPromedio();

        // Assert
        assertEquals(new BigDecimal("8.33"), resultado);
    }

    @Test
    void calcularPromedio_sinCalificaciones_retornaCero() {

        // Arrange
        Alumno alumno = Alumno.crear("Juan", "Garcia", "Lopez");

        // Act
        BigDecimal resultado = alumno.calcularPromedio();

        // Assert
        assertEquals(BigDecimal.ZERO.setScale(2), resultado);
    }

    // METODO AUXILIAR

    private Inscripcion inscripcionConCalificacion(BigDecimal valor) {

        Calificacion calificacion = Calificacion.builder()
                .calificacion(valor)
                .build();

        return Inscripcion.builder()
                .calificacion(calificacion)
                .build();
    }
}