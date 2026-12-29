package com.api.gestionInventario.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.api.gestionInventario.model.Enums.EstadoCompra;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
@Builder
public class CompraResumenDTO {

    private Integer idCompra;

    private String proveedor;

    private String usuario;

    private EstadoCompra estado;

    private BigDecimal total;

    private String observaciones;

    private LocalDateTime fechaHora;
}
