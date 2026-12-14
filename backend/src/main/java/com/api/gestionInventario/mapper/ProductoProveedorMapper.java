package com.api.gestionInventario.mapper;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.response.ProductoProveedorResponseDTO;
import com.api.gestionInventario.model.ProductoProveedor;

@Component
public class ProductoProveedorMapper {
    
    public ProductoProveedorResponseDTO toDTO(ProductoProveedor prodProv){
        if(prodProv == null) return null;

        return ProductoProveedorResponseDTO.builder()
                .idProductoProveedor(prodProv.getIdProductoProveedor())
                .producto(prodProv.getProducto().getNombreProducto())
                .proveedor(prodProv.getProveedor().getNombreProveedor())
                .precioCompra(prodProv.getPrecioCompra())
                .build();
    }
}
