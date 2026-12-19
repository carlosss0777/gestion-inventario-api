package com.api.gestionInventario.dto.response;

import java.time.LocalDateTime;

import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.model.Enums.TipoOrigen;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoInventarioResponseDTO {

    private Integer idMovimiento;

    private Integer idProducto;

    private String nombreProducto;

    private Integer idUsuario;

    private String nombreUsuario;

    private Integer idVenta;

    private Integer idCompra;

    private TipoMovimiento tipoMovimiento;

    private LocalDateTime fechaHora;

    private Integer cantidad;

    private TipoOrigen tipoOrigen;

    private String motivo;
}
