package com.api.gestionInventario.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter 
@NoArgsConstructor @AllArgsConstructor 
@Builder 
public class CategoriaResponseDTO {
    
    private Integer idCategoria;

    private String nombreCategoria;

    private String descripcion;
}
