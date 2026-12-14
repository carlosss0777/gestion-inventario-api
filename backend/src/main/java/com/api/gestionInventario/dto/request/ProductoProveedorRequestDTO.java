package com.api.gestionInventario.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoProveedorRequestDTO {

    @NotNull(message = "El producto es obligatorio")
    @Positive(message = "El id del producto debe ser positivo")
    private Integer idProducto;

    @NotNull(message = "El proveedor es obligatorio")
    @Positive(message = "El id del proveedor debe ser positivo")
    private Integer idProveedor;

    @NotNull(message = "El precio de compra es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio de compra no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El precio de compra admite hasta 8 enteros y 2 decimales")
    private BigDecimal precioCompra;
}
