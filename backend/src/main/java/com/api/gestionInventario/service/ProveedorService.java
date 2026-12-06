package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.request.ProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProveedorResponseDTO;

public interface ProveedorService {

    List<ProveedorResponseDTO> getAll();

    ProveedorResponseDTO getById(Integer id);

    ProveedorResponseDTO create(ProveedorRequestDTO dto);

    ProveedorResponseDTO update(Integer id, ProveedorUpdateDTO dto);

    void delete(Integer id);
}
