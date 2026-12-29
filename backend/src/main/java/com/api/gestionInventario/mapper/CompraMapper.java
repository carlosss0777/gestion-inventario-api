package com.api.gestionInventario.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.response.CompraResponseDTO;
import com.api.gestionInventario.dto.response.CompraResumenDTO;
import com.api.gestionInventario.dto.response.DetalleCompraVentaResponseDTO;
import com.api.gestionInventario.model.Compra;
import com.api.gestionInventario.model.DetalleCompra;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CompraMapper {
    
    private final DetalleCompraMapper dcMapper;

    public CompraResponseDTO toCompraDetalladaDTO(Compra c){
        if(c == null) return null;

        List<DetalleCompraVentaResponseDTO> detalles = new ArrayList<>();

        for(DetalleCompra dc: c.getDetalles()){

            DetalleCompraVentaResponseDTO dcMap = dcMapper.toDTO(dc);

            detalles.add(dcMap);
        }

        CompraResponseDTO compra = CompraResponseDTO.builder()
                .idCompra(c.getIdCompra())
                .proveedor(c.getProveedor().getNombreProveedor())
                .usuario(c.getUsuario().getNombreUsuario() + " " + c.getUsuario().getApellidoUsuario())
                .estado(c.getEstado())
                .total(c.getTotal())
                .observaciones(c.getObservaciones())
                .fechaHora(c.getFechaHora())
                .detalles(detalles)
                .build();

        return compra;
    }

    public CompraResumenDTO toCompraResumenDTO(Compra c){
        if(c == null) return null;

        CompraResumenDTO compra = CompraResumenDTO.builder()
                .idCompra(c.getIdCompra())
                .proveedor(c.getProveedor().getNombreProveedor())
                .usuario(c.getUsuario().getNombreUsuario() + " " + c.getUsuario().getApellidoUsuario())
                .estado(c.getEstado())
                .total(c.getTotal())
                .observaciones(c.getObservaciones())
                .fechaHora(c.getFechaHora())
                .build();

        return compra;

    }

}
