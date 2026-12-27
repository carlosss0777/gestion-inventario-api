package com.api.gestionInventario.mapper;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.response.MovimientoInventarioResponseDTO;
import com.api.gestionInventario.model.MovimientoInventario;
import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.model.Enums.TipoOrigen;

@Component
public class MovimientoInventarioMapper {

    public MovimientoInventarioResponseDTO toDTO(MovimientoInventario m){
        if(m == null) return null;

        MovimientoInventarioResponseDTO dto = MovimientoInventarioResponseDTO.builder()
                .idMovimiento(m.getIdMovimiento())
                .idProducto(m.getProducto().getIdProducto())
                .nombreProducto(m.getProducto().getNombreProducto())
                .usuario(m.getUsuario().getNombreUsuario() + " " + m.getUsuario().getApellidoUsuario())
                .fechaHora(m.getFechaHora())
                .cantidad(m.getCantidad())
                .motivo(m.getMotivo())
                .build();

        if(m.getVenta() != null){
            dto.setIdVenta(m.getVenta().getIdVenta());
            dto.setTipoMovimiento(TipoMovimiento.SALIDA);
            dto.setTipoOrigen(TipoOrigen.VENTA);
        }else{
            dto.setIdCompra(m.getCompra().getIdCompra());
            dto.setTipoMovimiento(TipoMovimiento.ENTRADA);
            dto.setTipoOrigen(TipoOrigen.COMPRA);
        }

        return dto;
    }
}
