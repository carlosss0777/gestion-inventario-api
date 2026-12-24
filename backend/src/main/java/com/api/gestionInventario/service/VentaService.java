package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.request.VentaRequestDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;
import com.api.gestionInventario.model.Enums.EstadoVenta;

public interface VentaService {
    
    List<VentaResponseDTO> getAll();

    VentaResponseDTO getById(Integer id);

    VentaResponseDTO create(VentaRequestDTO dto);

    List<VentaResponseDTO> getByEstado(EstadoVenta estado); 

    void anularVenta(Integer id);

}
