package com.example.escuela.controllers;

import com.example.escuela.docs.ProblemaDoc;
import com.example.escuela.services.CrudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@ApiResponse(responseCode = "400",
        description = "Los datos o parámetros proporcionados no son válidos",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDoc.class)))
@ApiResponse(responseCode = "500",
        description = "Ocurrió un error interno al procesar la solicitud",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDoc.class)))
public class CrudController<RQ, RS, S extends CrudService<RQ, RS>> {

    protected final S service;

    @GetMapping
    @Operation(summary = "Consultar todos los registros")
    @ApiResponse(responseCode = "200", description = "Listado de registros obtenido correctamente")
    public ResponseEntity<List<RS>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar registro por ID")
    @ApiResponse(responseCode = "200", description = "Registro encontrado correctamente")
    @ApiResponse(responseCode = "404", description = "No existe un registro con el identificador proporcionado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<RS> obtenerPorId(

            @Parameter(description = "Identificador único del registro", example = "1")
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero")
            Long id
    ) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo recurso")
    @ApiResponse(responseCode = "201", description = "Registro creado correctamente")
    @ApiResponse(responseCode = "404",
            description = "No existe alguno de los registros relacionados",
            content = @Content(
                    mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Conflicto con los datos enviados",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<RS> registrar(
            @Valid @RequestBody RQ request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.registrar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar registro existente")
    @ApiResponse(responseCode = "200", description = "Registro actualizado correctamente")
    @ApiResponse(responseCode = "404", description = "No existe un registro con el identificador proporcionado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Los cambios generan un conflicto con los registros existentes",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<RS> actualizar(

            @Parameter(description = "Identificador único del registro", example = "1")
            @PathVariable @Positive(message = "El identificador debe ser mayor que cero") Long id,

            @Valid @RequestBody RQ request
    ) {
        return ResponseEntity.ok(service.actualizar(request, id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar registro existente")
    @ApiResponse(responseCode = "204", description = "Registro eliminado correctamente")
    @ApiResponse(responseCode = "404", description = "No existe un registro con el identificador proporcionado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "El registro tiene dependencias que impiden su eliminación",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<Void> eliminar(

            @Parameter(description = "Identificador único del registro", example = "1")
            @PathVariable @Positive(message = "El identificador debe ser mayor que cero") Long id

    ) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}