package com.api.gestionInventario.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
public class VentaRequestDTO {
    
    @Size(max = 100, message = "El nombre del cliente no puede exceder los 100 caracteres")
    @NotNull(message = "El nombre del cliente no puede ser nulo")
    private String nombreCliente;

    @Size(max = 150, message = "El motivo no puede exceder los 150 caracteres")
    private String motivo;

    @Valid
    @NotEmpty(message = "La lista de detalles de venta no puede estar vacía")
    private List<DetalleVentaRequestDTO> detalles; 
}
