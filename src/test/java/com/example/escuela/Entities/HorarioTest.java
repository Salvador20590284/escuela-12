package com.example.escuela.Entities;

import com.example.escuela.entities.Aula;
import com.example.escuela.entities.Curso;
import com.example.escuela.entities.Grupo;
import com.example.escuela.entities.Horario;
import com.example.escuela.entities.Maestro;
import com.example.escuela.enums.DiaSemana;
import com.example.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HorarioTest {

    // CREATE

    @Test
    void create_datosValidos_retornaHorario() {

        // Arrange
        Grupo grupo = crearGrupo();
        DiaSemana dia = DiaSemana.LUNES;
        String horaInicio = "08:00";
        String horaFin = "10:00";

        // Act
        Horario horario = Horario.create(
                grupo, dia, horaInicio, horaFin);

        // Assert
        assertSame(grupo, horario.getGrupo());
        assertEquals(DiaSemana.LUNES, horario.getDiaSemana());
        assertEquals("08:00", horario.getHoraInicio());
        assertEquals("10:00", horario.getHoraFin());
    }

    @Test
    void create_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();
        DiaSemana dia = DiaSemana.LUNES;
        String horaInicio = "10:00";
        String horaFin = "08:00";

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Horario.create(
                        grupo, dia, horaInicio, horaFin));
    }

    // ACTUALIZAR

    @Test
    void actualizar_datosValidos_actualizaCampos() {

        // Arrange
        Horario horario = Horario.create(
                crearGrupo(),
                DiaSemana.LUNES,
                "08:00",
                "10:00");

        Grupo nuevoGrupo = crearGrupo();

        // Act
        horario.actualizar(
                nuevoGrupo,
                DiaSemana.MARTES,
                "12:00",
                "14:00");

        // Assert
        assertSame(nuevoGrupo, horario.getGrupo());
        assertEquals(DiaSemana.MARTES, horario.getDiaSemana());
        assertEquals("12:00", horario.getHoraInicio());
        assertEquals("14:00", horario.getHoraFin());
    }

    @Test
    void actualizar_horaFinInvalida_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();

        Horario horario = Horario.create(
                grupo,
                DiaSemana.LUNES,
                "08:00",
                "10:00");

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> horario.actualizar(
                        grupo,
                        DiaSemana.MARTES,
                        "12:00",
                        "25:00"));
    }

    // METODO AUXILIAR

    private Grupo crearGrupo() {

        Curso curso = Curso.create(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        Maestro maestro = Maestro.create(
                "Juan",
                "Garcia",
                "Lopez",
                "juan@correo.com",
                "4271234567");

        Aula aula = Aula.create("Aula 101", 30);

        return Grupo.create(
                curso, maestro, aula, "2026-01");
    }

    @Test
    void create_grupoNulo_lanzaDatoInvalidoException() {

        // Arrange
        DiaSemana dia = DiaSemana.LUNES;

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Horario.create(
                        null, dia, "08:00", "10:00"));
    }

    @Test
    void create_diaNulo_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Horario.create(
                        grupo, null, "08:00", "10:00"));
    }

    @Test
    void create_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Horario.create(
                        grupo,
                        DiaSemana.LUNES,
                        "08:00",
                        "08:00"));
    }

    @Test
    void create_formatoHoraInvalido_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Horario.create(
                        grupo,
                        DiaSemana.LUNES,
                        "8:00",
                        "10:00"));
    }

    @Test
    void validarDatos_datosValidos_noLanzaExcepcion() {

        // Arrange
        Grupo grupo = crearGrupo();

        // Act + Assert
        assertDoesNotThrow(
                () -> Horario.validarDatos(
                        grupo,
                        DiaSemana.LUNES,
                        "08:00",
                        "10:00"));
    }

    @Test
    void validarDatos_horaFinAnteriorAHoraInicio_lanzaDatoInvalidoException() {

        // Arrange
        Grupo grupo = crearGrupo();

        // Act + Assert
        assertThrows(DatoInvalidoException.class,
                () -> Horario.validarDatos(
                        grupo,
                        DiaSemana.LUNES,
                        "10:00",
                        "08:00"));
    }

    @Test
    void obtenerHorario_datosValidos_retornaHorarioFormateado() {

        // Arrange
        Horario horario = Horario.create(
                crearGrupo(),
                DiaSemana.LUNES,
                "08:00",
                "10:00");

        // Act
        String resultado = horario.obtenerHorario();

        // Assert
        assertEquals("Lunes 08:00 - 10:00", resultado);
    }


}