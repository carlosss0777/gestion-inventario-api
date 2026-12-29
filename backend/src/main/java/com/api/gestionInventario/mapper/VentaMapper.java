package com.api.gestionInventario.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.response.DetalleCompraVentaResponseDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;
import com.api.gestionInventario.dto.response.VentaResumenDTO;
import com.api.gestionInventario.model.DetalleVenta;
import com.api.gestionInventario.model.Venta;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class VentaMapper {
    private final DetalleVentaMapper dvMapper;
    
    public VentaResponseDTO toVentaDetalladaDTO(Venta v){
        if(v == null) return null;

        List<DetalleCompraVentaResponseDTO> detalles = new ArrayList<>();

        for(DetalleVenta dv: v.getDetalles()){
            
            DetalleCompraVentaResponseDTO dvMap = dvMapper.toDTO(dv);

            detalles.add(dvMap);
        }

        VentaResponseDTO venta = VentaResponseDTO.builder()
                .idVenta(v.getIdVenta())
                .vendedor(v.getUsuario().getNombreUsuario() + " " + v.getUsuario().getApellidoUsuario())
                .cliente(v.getNombreCliente())
                .estado(v.getEstado())
                .total(v.getTotal())
                .fechaHora(v.getFechaHora())
                .detalles(detalles)
                .build();

        return venta;
    }

    public VentaResumenDTO toVentaResumenDTO(Venta v){
        if(v == null) return null;

        VentaResumenDTO venta = VentaResumenDTO.builder()
                .idVenta(v.getIdVenta())
                .vendedor(v.getUsuario().getNombreUsuario() + " " + v.getUsuario().getApellidoUsuario())
                .cliente(v.getNombreCliente())
                .estado(v.getEstado())
                .total(v.getTotal())
                .fechaHora(v.getFechaHora())
                .build();

        return venta;
    }

}
