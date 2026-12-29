package com.api.gestionInventario.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.api.gestionInventario.model.Enums.EstadoVenta;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
@Builder
public class VentaResponseDTO {

    private Integer idVenta;

    private String vendedor;

    private String cliente;

    private EstadoVenta estado;

    private BigDecimal total;

    private LocalDateTime fechaHora;
    
    private List<DetalleCompraVentaResponseDTO> detalles;
}
