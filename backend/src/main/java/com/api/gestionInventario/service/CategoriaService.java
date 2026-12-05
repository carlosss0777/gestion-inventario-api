package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.request.CategoriaRequestDTO;
import com.api.gestionInventario.dto.request.CategoriaUpdateDTO;
import com.api.gestionInventario.dto.response.CategoriaResponseDTO;

public interface CategoriaService {
    
    List<CategoriaResponseDTO> getAll();
    CategoriaResponseDTO getById(Integer id);
    CategoriaResponseDTO create(CategoriaRequestDTO dto);
    CategoriaResponseDTO update(Integer id, CategoriaUpdateDTO dto);
    void delete(Integer id);
}
