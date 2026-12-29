package com.api.gestionInventario.mapper;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.request.DetalleVentaRequestDTO;
import com.api.gestionInventario.dto.response.DetalleCompraVentaResponseDTO;
import com.api.gestionInventario.model.DetalleVenta;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.model.Venta;

@Component
public class DetalleVentaMapper {

    public DetalleCompraVentaResponseDTO toDTO(DetalleVenta dv){
        if(dv == null) return null;

        DetalleCompraVentaResponseDTO detalle = DetalleCompraVentaResponseDTO.builder()
                .idProducto(dv.getProducto().getIdProducto())
                .producto(dv.getProducto().getNombreProducto())
                .cantidad(dv.getCantidad())
                .precio(dv.getPrecioUnitario())
                .build();

        return detalle;
    }

    public DetalleVenta toEntity(DetalleVentaRequestDTO dto, Venta v, Producto p){
        if(dto == null) return null;

        DetalleVenta dv = DetalleVenta.builder()
                .venta(v)
                .producto(p)
                .cantidad(dto.getCantidad())
                .precioUnitario(p.getPrecio())
                .build();

        return dv;
    }
}
