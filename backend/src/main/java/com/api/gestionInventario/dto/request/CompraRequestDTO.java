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
public class CompraRequestDTO {

    @NotNull(message = "El proveedor es obligatorio")
    private Integer idProveedor;

    @Size(max = 200, message = "El motivo no puede exceder los 150 caracteres")  
    private String observaciones;

    @Valid
    @NotEmpty(message = "La lista de detalles de compra no puede estar vacía")
    private List<DetalleCompraRequestDTO> detalles;
}
