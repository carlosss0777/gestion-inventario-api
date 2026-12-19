package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.request.VentaRequestDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;

public interface VentaService {
    
    List<VentaResponseDTO> getAll();

    VentaResponseDTO getById(Integer id);

    VentaResponseDTO create(VentaRequestDTO dto);

}
