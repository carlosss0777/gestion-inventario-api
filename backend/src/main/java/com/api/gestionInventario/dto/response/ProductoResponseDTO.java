package com.api.gestionInventario.dto.response;

import java.math.BigDecimal;

import com.api.gestionInventario.model.Enums.NivelStock;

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

    private String nombreProducto;

    private String categoria;

    private BigDecimal precio;

    private Integer stockActual;

    private Integer stockMinimo;

    private NivelStock nivelStock;

    private String descripcion;
}
