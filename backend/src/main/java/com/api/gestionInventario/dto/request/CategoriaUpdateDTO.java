package com.api.gestionInventario.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter 
@NoArgsConstructor @AllArgsConstructor 
public class CategoriaUpdateDTO {
    
    @Size(max = 150) 
    private String nombreCategoria;

    @Size(max = 200)
    private String descripcion;
}
