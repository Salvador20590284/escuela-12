package com.example.escuela.services.maestros;

import com.example.escuela.dto.Maestro.MaestroRequest;
import com.example.escuela.dto.Maestro.MaestroResponse;
import com.example.escuela.services.CrudService;

import java.util.List;

public interface MaestroService extends CrudService<MaestroRequest, MaestroResponse> {

    List<MaestroResponse> listar();

    MaestroResponse obtenerPorId(Long id);

    MaestroResponse registrar(MaestroRequest request);

    MaestroResponse actualizar(MaestroRequest request, Long id);

    void eliminar(Long id);
}