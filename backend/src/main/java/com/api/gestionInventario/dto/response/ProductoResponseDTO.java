package com.api.gestionInventario.dto.response;

import java.math.BigDecimal;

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
public class ProductoResponseDTO {

    private Integer idProducto;

    private String nombreCategoria;

    private String nombreProducto;

    private BigDecimal precio;

    private Integer stockActual;

    private Integer stockMinimo;

    private String descripcion;
}
