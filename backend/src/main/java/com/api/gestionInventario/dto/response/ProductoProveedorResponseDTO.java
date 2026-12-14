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
public class ProductoProveedorResponseDTO {

    private Integer idProductoProveedor;

    private String producto;

    private String proveedor;

    private BigDecimal precioCompra;
}
