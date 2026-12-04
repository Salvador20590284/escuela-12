package com.example.escuela.Controllers;

import com.example.escuela.controllers.InscripcionController;
import com.example.escuela.dto.Inscripcion.InscripcionRequest;
import com.example.escuela.dto.Inscripcion.InscripcionResponse;
import com.example.escuela.dto.datos.DatosAlumno;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.inscripciones.InscripcionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InscripcionController.class)
class InscripcionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private InscripcionService inscripcionService;

    private InscripcionRequest inscripcionRequest;
    private InscripcionResponse inscripcionResponse;

    private DatosAlumno datosAlumno;
    private DatosGrupoResumen datosGrupo;

    @BeforeEach
    void setUp() {

        inscripcionRequest = new InscripcionRequest(
                1L, 2L);

        datosAlumno = new DatosAlumno(
                "Juan Garcia Lopez",
                "A202600001",
                "juan.garcia@alumnos.com",
                "10/01/2026");

        datosGrupo = new DatosGrupoResumen(
                "Programacion Java",
                "Pedro Ramirez Martinez",
                "Aula 101",
                "2026-01");

        inscripcionResponse = new InscripcionResponse(
                1L,
                datosAlumno,
                datosGrupo,
                null,
                "15/01/2026");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraInscripcion()
            throws Exception {

        // Arrange
        when(inscripcionService.registrar(inscripcionRequest))
                .thenReturn(inscripcionResponse);

        // Act + Assert
        mockMvc.perform(post("/API/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscripcionRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.alumno.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.alumno.matricula")
                        .value("A202600001"))
                .andExpect(jsonPath("$.grupo.curso")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.grupo.periodo")
                        .value("2026-01"))
                .andExpect(jsonPath("$.calificacion").hasJsonPath())
                .andExpect(jsonPath("$.calificacion").doesNotExist())
                .andExpect(jsonPath("$.fechaInscripcion")
                        .value("15/01/2026"));

        verify(inscripcionService).registrar(inscripcionRequest);
    }

    @Test
    void registrar_alumnoYGrupoDuplicados_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(inscripcionService.registrar(inscripcionRequest))
                .thenThrow(new ConflictoException(
                        "El alumno ya se encuentra inscrito en el grupo"));

        // Act + Assert
        mockMvc.perform(post("/API/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscripcionRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("El alumno ya se encuentra inscrito en el grupo"));
    }

    @Test
    void registrar_alumnoInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        InscripcionRequest request =
                new InscripcionRequest(99L, 2L);

        when(inscripcionService.registrar(request))
                .thenThrow(new RecursoNoEncontradoException(
                        "Alumno no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(post("/API/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Alumno no encontrado con id: 99"));
    }

    @Test
    void registrar_bodyVacio_retorna400()
            throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/API/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(inscripcionService, never()).registrar(any());
    }

    @Test
    void registrar_idAlumnoNulo_retorna400()
            throws Exception {

        // Arrange
        InscripcionRequest request =
                new InscripcionRequest(null, 2L);

        // Act + Assert
        mockMvc.perform(post("/API/inscripcion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("idAlumno: El ID del alumno es requerido"));

        verify(inscripcionService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_inscripcionExistente_retornaInscripcion()
            throws Exception {

        // Arrange
        when(inscripcionService.obtenerPorId(1L))
                .thenReturn(inscripcionResponse);

        // Act + Assert
        mockMvc.perform(get("/API/inscripcion/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.alumno.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.grupo.curso")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.grupo.periodo")
                        .value("2026-01"))
                .andExpect(jsonPath("$.fechaInscripcion")
                        .value("15/01/2026"));

        verify(inscripcionService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(inscripcionService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Inscripcion no encontrada con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/API/inscripcion/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Inscripcion no encontrada con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400()
            throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/API/inscripcion/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(inscripcionService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400()
            throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/API/inscripcion/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(inscripcionService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conInscripciones_retornaLista()
            throws Exception {

        // Arrange
        when(inscripcionService.listar())
                .thenReturn(List.of(inscripcionResponse));

        // Act + Assert
        mockMvc.perform(get("/API/inscripcion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].alumno.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$[0].grupo.curso")
                        .value("Programacion Java"));

        verify(inscripcionService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(inscripcionService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/API/inscripcion"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_otroGrupoValido_actualizaInscripcion()
            throws Exception {

        // Arrange
        InscripcionRequest request =
                new InscripcionRequest(1L, 3L);

        DatosGrupoResumen datosOtroGrupo =
                new DatosGrupoResumen(
                        "Programacion Java",
                        "Pedro Ramirez Martinez",
                        "Aula 101",
                        "2026-02");

        InscripcionResponse response = new InscripcionResponse(
                1L,
                datosAlumno,
                datosOtroGrupo,
                null,
                "15/01/2026");

        when(inscripcionService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/API/inscripcion/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.alumno.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.grupo.periodo")
                        .value("2026-02"))
                .andExpect(jsonPath("$.fechaInscripcion")
                        .value("15/01/2026"));

        verify(inscripcionService).actualizar(request, 1L);
    }

    @Test
    void actualizar_combinacionYaExistente_lanzaConflictoException()
            throws Exception {

        // Arrange
        InscripcionRequest request =
                new InscripcionRequest(1L, 3L);

        when(inscripcionService.actualizar(request, 1L))
                .thenThrow(new ConflictoException(
                        "El alumno ya se encuentra inscrito en el grupo"));

        // Act + Assert
        mockMvc.perform(put("/API/inscripcion/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("El alumno ya se encuentra inscrito en el grupo"));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinCalificacion_eliminaInscripcion()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/API/inscripcion/{id}", id))
                .andExpect(status().isNoContent());

        verify(inscripcionService).eliminar(id);
    }

    @Test
    void eliminar_conCalificacion_lanzaEntidadRelacionadaException()
            throws Exception {

        // Arrange
        doThrow(new EntidadRelacionadaException(
                "No se puede eliminar la inscripción ya que "
                        + "tiene una calificación asociada"))
                .when(inscripcionService).eliminar(1L);

        // Act + Assert
        mockMvc.perform(delete("/API/inscripcion/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("No se puede eliminar la inscripción ya que "
                                + "tiene una calificación asociada"));
    }
}