package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.request.ProductoRequestDTO;
import com.api.gestionInventario.dto.request.ProductoUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoResponseDTO;

public interface ProductoService {

    List<ProductoResponseDTO> getAll();

    ProductoResponseDTO getById(Integer id);

    ProductoResponseDTO create(ProductoRequestDTO dto);

    ProductoResponseDTO update(Integer id, ProductoUpdateDTO dto);

    void delete(Integer id);

    List<ProductoResponseDTO> consultarStockBajo();

}
