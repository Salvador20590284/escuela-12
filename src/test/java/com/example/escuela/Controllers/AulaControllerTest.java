package com.example.escuela.Controllers;

import com.example.escuela.controllers.AulaController;
import com.example.escuela.dto.Aula.AulaRequest;
import com.example.escuela.dto.Aula.AulaResponse;
import com.example.escuela.exceptions.ConflictoException;
import com.example.escuela.exceptions.EntidadRelacionadaException;
import com.example.escuela.exceptions.RecursoNoEncontradoException;
import com.example.escuela.services.aulas.AulaServices;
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

@WebMvcTest(AulaController.class)
class AulaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AulaServices aulaService;

    private AulaRequest aulaRequest;
    private AulaResponse aulaResponse;

    @BeforeEach
    void setUp() {

        aulaRequest = new AulaRequest(
                "Aula 101", 30);

        aulaResponse = new AulaResponse(
                1L, "Aula 101", 30);
    }

    // ---------- registrar() ----------

    @Test
    void registrar_datosValidos_registraAula()
            throws Exception {

        // Arrange
        when(aulaService.registrar(aulaRequest))
                .thenReturn(aulaResponse);

        // Act + Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aulaRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.capacidad").value(30));

        verify(aulaService).registrar(aulaRequest);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException()
            throws Exception {

        // Arrange
        when(aulaService.registrar(aulaRequest))
                .thenThrow(new ConflictoException(
                        "Ya existe un aula con el nombre: Aula 101"));

        // Act + Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aulaRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un aula con el nombre: Aula 101"));
    }

    @Test
    void registrar_bodyVacio_retorna400()
            throws Exception {

        // Arrange
        String body = "";

        // Act + Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail").isNotEmpty());

        verify(aulaService, never()).registrar(any());
    }

    // ---------- obtenerPorId() ----------

    @Test
    void obtenerPorId_aulaExistente_retornaAula()
            throws Exception {

        // Arrange
        when(aulaService.obtenerPorId(1L))
                .thenReturn(aulaResponse);

        // Act + Assert
        mockMvc.perform(get("/api/aulas/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.capacidad").value(30));

        verify(aulaService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException()
            throws Exception {

        // Arrange
        when(aulaService.obtenerPorId(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Aula no encontrada con id: 99"));

        // Act + Assert
        mockMvc.perform(get("/api/aulas/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Aula no encontrada con id: 99"));
    }

    @Test
    void obtenerPorId_idCero_retorna400()
            throws Exception {

        // Arrange
        Long id = 0L;

        // Act + Assert
        mockMvc.perform(get("/api/aulas/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(aulaService, never()).obtenerPorId(any());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400()
            throws Exception {

        // Arrange
        Long id = -1L;

        // Act + Assert
        mockMvc.perform(get("/api/aulas/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Uno o más parámetros no son válidos."))
                .andExpect(jsonPath("$.errores[0]")
                        .value("El identificador debe ser mayor que cero"));

        verify(aulaService, never()).obtenerPorId(any());
    }

    // ---------- listar() ----------

    @Test
    void listar_conAulas_retornaLista()
            throws Exception {

        // Arrange
        when(aulaService.listar())
                .thenReturn(List.of(aulaResponse));

        // Act + Assert
        mockMvc.perform(get("/api/aulas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Aula 101"))
                .andExpect(jsonPath("$[0].capacidad").value(30));

        verify(aulaService).listar();
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion()
            throws Exception {

        // Arrange
        when(aulaService.listar())
                .thenThrow(new RuntimeException(
                        "Error de repositorio"));

        // Act + Assert
        mockMvc.perform(get("/api/aulas"))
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
        AulaRequest request = new AulaRequest(
                "Aula 101", 40);

        AulaResponse response = new AulaResponse(
                1L, "Aula 101", 40);

        when(aulaService.actualizar(request, 1L))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/aulas/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.capacidad").value(40));

        verify(aulaService).actualizar(request, 1L);
    }

    @Test
    void actualizar_nombreDeOtraAula_lanzaConflictoException()
            throws Exception {

        // Arrange
        AulaRequest request = new AulaRequest(
                "Aula 102", 40);

        when(aulaService.actualizar(request, 1L))
                .thenThrow(new ConflictoException(
                        "Ya existe un aula con el nombre: Aula 102"));

        // Act + Assert
        mockMvc.perform(put("/api/aulas/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("Ya existe un aula con el nombre: Aula 102"));
    }

    // ---------- eliminar() ----------

    @Test
    void eliminar_sinGrupos_eliminaAula()
            throws Exception {

        // Arrange
        Long id = 1L;

        // Act + Assert
        mockMvc.perform(delete("/api/aulas/{id}", id))
                .andExpect(status().isNoContent());

        verify(aulaService).eliminar(id);
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException()
            throws Exception {

        // Arrange
        doThrow(new EntidadRelacionadaException(
                "No se puede eliminar el aula ya que "
                        + "tiene grupos asignados"))
                .when(aulaService).eliminar(1L);

        // Act + Assert
        mockMvc.perform(delete("/api/aulas/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(
                        "application/problem+json"))
                .andExpect(jsonPath("$.detail")
                        .value("No se puede eliminar el aula ya que "
                                + "tiene grupos asignados"));
    }
}