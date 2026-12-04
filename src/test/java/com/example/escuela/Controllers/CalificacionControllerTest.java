package com.example.escuela.Controllers;

import com.example.escuela.controllers.CalificacionController;
import com.example.escuela.dto.Calificacion.CalificacionRequest;
import com.example.escuela.dto.Calificacion.CalificacionResponse;
import com.example.escuela.dto.datos.DatosAlumno;
import com.example.escuela.dto.datos.DatosGrupoResumen;
import com.example.escuela.dto.datos.DatosInscripcion;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.calificaciones.CalificacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CalificacionController.class)
class CalificacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CalificacionService calificacionService;

    private CalificacionRequest calificacionRequest;
    private CalificacionResponse calificacionResponse;

    private DatosInscripcion datosInscripcion;

    @BeforeEach
    void setUp() {

        calificacionRequest = new CalificacionRequest(
                2L,
                new BigDecimal("8.5"));

        DatosAlumno datosAlumno = new DatosAlumno(
                "Juan Garcia Lopez",
                "A202600001",
                "juan.garcia@alumnos.com",
                "10/01/2026");

        DatosGrupoResumen datosGrupo =
                new DatosGrupoResumen(
                        "Programacion Java",
                        "Pedro Ramirez Martinez",
                        "Aula 101",
                        "2026-01");

        datosInscripcion = new DatosInscripcion(
                datosAlumno,
                datosGrupo,
                "15/01/2026");

        calificacionResponse = new CalificacionResponse(
                1L,
                datosInscripcion,
                new BigDecimal("8.5"),
                "11/02/2026");
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraCalificacion()
            throws Exception {

        // Arrange
        when(calificacionService.registrar(calificacionRequest))
                .thenReturn(calificacionResponse);

        // Act + Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                calificacionRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.calificacion").value(8.5))
                .andExpect(jsonPath("$.inscripcion.alumno.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.inscripcion.grupo.curso")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.inscripcion.grupo.periodo")
                        .value("2026-01"))
                .andExpect(jsonPath("$.fechaRegistro")
                        .value("11/02/2026"));

        verify(calificacionService)
                .registrar(calificacionRequest);
    }

    @Test
    void registrar_inscripcionYaCalificada_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(calificacionService.registrar(calificacionRequest))
                .thenThrow(new ConflictoException(
                        "La inscripción ya tiene una calificación registrada"));

        // Act + Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                calificacionRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("La inscripción ya tiene una calificación registrada"));
    }

    @Test
    void registrar_inscripcionInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        CalificacionRequest request =
                new CalificacionRequest(
                        99L,
                        new BigDecimal("8.5"));

        when(calificacionService.registrar(request))
                .thenThrow(new RecursoNoEncontradoException(
                        "Inscripcion no encontrada con id: 99"));

        // Act + Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Inscripcion no encontrada con id: 99"));
    }

    @Test
    void registrar_calificacionNula_retorna400()
            throws Exception {

        // Arrange
        CalificacionRequest request =
                new CalificacionRequest(2L, null);

        // Act + Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("calificacion: La calificación es requerida"));

        verify(calificacionService, never()).registrar(any());
    }

    @Test
    void registrar_bodyVacio_retorna400()
            throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(calificacionService, never()).registrar(any());
    }

    @Test
    void registrar_idInscripcionNulo_retorna400()
            throws Exception {

        // Arrange
        CalificacionRequest request =
                new CalificacionRequest(
                        null,
                        new BigDecimal("8.5"));

        // Act + Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Los datos enviados no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("idInscripcion: El ID de la inscripción es requerido"));

        verify(calificacionService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_calificacionExistente_retornaCalificacion()
            throws Exception {

        // Arrange
        when(calificacionService.obtenerPorId(1L))
                .thenReturn(calificacionResponse);

        // Act + Assert
        mockMvc.perform(get("/api/calificaciones/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.calificacion").value(8.5))
                .andExpect(jsonPath("$.inscripcion.alumno.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.inscripcion.grupo.curso")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.fechaRegistro")
                        .value("11/02/2026"));

        verify(calificacionService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(calificacionService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Calificacion no encontrada con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/calificaciones/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Calificacion no encontrada con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400()
            throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/api/calificaciones/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(calificacionService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400()
            throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/api/calificaciones/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(calificacionService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conCalificaciones_retornaLista()
            throws Exception {

        // Arrange
        when(calificacionService.listar())
                .thenReturn(List.of(calificacionResponse));

        // Act + Assert
        mockMvc.perform(get("/api/calificaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].calificacion").value(8.5))
                .andExpect(jsonPath("$[0].inscripcion.alumno.nombre")
                        .value("Juan Garcia Lopez"));

        verify(calificacionService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(calificacionService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/api/calificaciones"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_valorValido_actualizaCalificacion()
            throws Exception {

        // Arrange
        CalificacionRequest request =
                new CalificacionRequest(
                        2L,
                        new BigDecimal("9.5"));

        CalificacionResponse response =
                new CalificacionResponse(
                        1L,
                        datosInscripcion,
                        new BigDecimal("9.5"),
                        "11/02/2026");

        when(calificacionService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/calificaciones/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.calificacion").value(9.5))
                .andExpect(jsonPath("$.inscripcion.alumno.nombre")
                        .value("Juan Garcia Lopez"))
                .andExpect(jsonPath("$.fechaRegistro")
                        .value("11/02/2026"));

        verify(calificacionService).actualizar(request, 1L);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(calificacionService.actualizar(
                calificacionRequest, 99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Calificacion no encontrada con id: 99"));

        // Act + Assert
        mockMvc.perform(put("/api/calificaciones/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                calificacionRequest)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Calificacion no encontrada con id: 99"));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_calificacionExistente_eliminaCalificacion()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/api/calificaciones/{id}", id))
                .andExpect(status().isNoContent());

        verify(calificacionService).eliminar(id);
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        doThrow(new RecursoNoEncontradoException(
                "Calificacion no encontrada con id: 99"))
                .when(calificacionService).eliminar(99L);

        // Act + Assert
        mockMvc.perform(delete("/api/calificaciones/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Calificacion no encontrada con id: 99"));
    }
}