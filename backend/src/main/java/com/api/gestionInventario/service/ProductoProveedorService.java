package com.api.gestionInventario.service;

import java.util.List;

import com.api.gestionInventario.dto.request.ProductoProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProductoProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoProveedorResponseDTO;

public interface ProductoProveedorService {

    List<ProductoProveedorResponseDTO> getAll();

    ProductoProveedorResponseDTO getById(Integer id);

    ProductoProveedorResponseDTO create(ProductoProveedorRequestDTO dto);

    List<ProductoProveedorResponseDTO> getProductosPorProveedor(Integer idProveedor);

    List<ProductoProveedorResponseDTO> getProveedoresPorProducto(Integer idProducto);

    ProductoProveedorResponseDTO update(Integer idProductoProveedor, ProductoProveedorUpdateDTO dto);

    void delete(Integer idProductoProveedor);
}
