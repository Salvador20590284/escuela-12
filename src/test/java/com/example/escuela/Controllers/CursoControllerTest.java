package com.example.escuela.Controllers;

import com.example.escuela.controllers.CursoController;
import com.example.escuela.dto.Curso.CursoRequest;
import com.example.escuela.dto.Curso.CursoResponse;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.cursos.CursoService;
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

@WebMvcTest(CursoController.class)
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CursoService cursoService;

    private CursoRequest cursoRequest;
    private CursoResponse cursoResponse;

    @BeforeEach
    void setUp() {

        cursoRequest = new CursoRequest(
                "Programacion Java",
                "Fundamentos de Java",
                5);

        cursoResponse = new CursoResponse(
                1L,
                "Programacion Java",
                "Fundamentos de Java",
                5);
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraCurso()
            throws Exception {

        // Arrange
        when(cursoService.registrar(cursoRequest))
                .thenReturn(cursoResponse);

        // Act + Assert
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cursoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Fundamentos de Java"))
                .andExpect(jsonPath("$.creditos").value(5));

        verify(cursoService).registrar(cursoRequest);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(cursoService.registrar(cursoRequest))
                .thenThrow(new ConflictoException(
                        "Ya existe un curso con el nombre: "
                                + cursoRequest.nombre()));

        // Act + Assert
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cursoRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un curso con el nombre: "
                                + cursoRequest.nombre()));
    }

    @Test
    void registrar_bodyVacio_retorna400()
            throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(cursoService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_cursoExistente_retornaCurso()
            throws Exception {

        // Arrange
        when(cursoService.obtenerPorId(1L))
                .thenReturn(cursoResponse);

        // Act + Assert
        mockMvc.perform(get("/api/cursos/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Fundamentos de Java"))
                .andExpect(jsonPath("$.creditos").value(5));

        verify(cursoService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(cursoService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Curso no encontrado con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/cursos/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Curso no encontrado con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400()
            throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/api/cursos/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(cursoService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400()
            throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/api/cursos/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(cursoService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conCursos_retornaLista()
            throws Exception {

        // Arrange
        when(cursoService.listar())
                .thenReturn(List.of(cursoResponse));

        // Act + Assert
        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$[0].descripcion")
                        .value("Fundamentos de Java"))
                .andExpect(jsonPath("$[0].creditos").value(5));

        verify(cursoService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(cursoService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Error interno del servidor. Contacte al administrador."));
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_mismoNombrePropio_noLanzaConflicto()
            throws Exception {

        // Arrange
        CursoRequest request = new CursoRequest(
                "Programacion Java",
                "Programacion avanzada con Java",
                6);

        CursoResponse response = new CursoResponse(
                1L,
                "Programacion Java",
                "Programacion avanzada con Java",
                6);

        when(cursoService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/cursos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Programacion Java"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Programacion avanzada con Java"))
                .andExpect(jsonPath("$.creditos").value(6));

        verify(cursoService).actualizar(request, 1L);
    }

    @Test
    void actualizar_nombreDeOtroCurso_lanzaConflictoException()
            throws Exception {

        // Arrange
        CursoRequest request = new CursoRequest(
                "Bases de Datos",
                "Fundamentos de SQL",
                6);

        when(cursoService.actualizar(request, 1L))
                .thenThrow(new ConflictoException(
                        "Ya existe un curso con el nombre: "
                                + request.nombre()));

        // Act + Assert
        mockMvc.perform(put("/api/cursos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un curso con el nombre: "
                                + request.nombre()));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinGrupos_eliminaCurso()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/api/cursos/{id}", id))
                .andExpect(status().isNoContent());

        verify(cursoService).eliminar(id);
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException()
            throws Exception {

        // Arrange
        doThrow(new EntidadRelacionadaException(
                "No se puede eliminar el curso ya que "
                        + "tiene grupos asignados"))
                .when(cursoService).eliminar(1L);

        // Act + Assert
        mockMvc.perform(delete("/api/cursos/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("No se puede eliminar el curso ya que "
                                + "tiene grupos asignados"));
    }
}