package com.api.gestionInventario.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
@Builder
public class DetalleVentaResponseDTO {

    private Integer idProducto;

    private String producto;

    private Integer cantidad;

    private BigDecimal precioUnitario;
}