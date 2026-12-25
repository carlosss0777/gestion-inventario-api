package com.api.gestionInventario.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.api.gestionInventario.dto.request.VentaRequestDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;
import com.api.gestionInventario.dto.response.VentaResumenDTO;
import com.api.gestionInventario.model.Enums.EstadoVenta;

public interface VentaService {
    
    Page<VentaResumenDTO> get(EstadoVenta estado, Pageable pageable);

    VentaResponseDTO getById(Integer id);

    VentaResponseDTO create(VentaRequestDTO dto);

    void anularVenta(Integer id);

}
