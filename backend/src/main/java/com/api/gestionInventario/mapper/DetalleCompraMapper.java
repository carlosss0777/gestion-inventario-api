package com.api.gestionInventario.mapper;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.request.DetalleCompraRequestDTO;
import com.api.gestionInventario.dto.response.DetalleCompraVentaResponseDTO;
import com.api.gestionInventario.model.Compra;
import com.api.gestionInventario.model.DetalleCompra;
import com.api.gestionInventario.model.Producto;

@Component
public class DetalleCompraMapper {
    
    public DetalleCompraVentaResponseDTO toDTO(DetalleCompra dc){
        if(dc == null) return null;

        DetalleCompraVentaResponseDTO detalle = DetalleCompraVentaResponseDTO.builder()
                .idProducto(dc.getProducto().getIdProducto())
                .producto(dc.getProducto().getNombreProducto())
                .cantidad(dc.getCantidad())
                .precio(dc.getCostoUnitario())
                .build();

        return detalle;
    }

    public DetalleCompra toEntity(DetalleCompraRequestDTO dto, Compra c, Producto p){

        DetalleCompra dc = DetalleCompra.builder()
                .compra(c)
                .producto(p)
                .cantidad(dto.getCantidad())
                .costoUnitario(p.getPrecio())
                .build();

        return dc;

    }
}
