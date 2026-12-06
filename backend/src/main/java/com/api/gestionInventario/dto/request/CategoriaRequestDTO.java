package com.api.gestionInventario.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter 
@NoArgsConstructor @AllArgsConstructor 
public class CategoriaRequestDTO {
    
    @NotBlank(message = "El nombre de la categoria es obligatorio")
    @Size(max = 150) 
    private String nombreCategoria;

    @Size(max = 200)
    private String descripcion;
}
