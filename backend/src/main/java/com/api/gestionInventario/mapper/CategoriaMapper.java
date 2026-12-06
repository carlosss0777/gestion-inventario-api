package com.api.gestionInventario.mapper;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.request.CategoriaRequestDTO;
import com.api.gestionInventario.dto.response.CategoriaResponseDTO;
import com.api.gestionInventario.model.Categoria;

@Component
public class CategoriaMapper {  

    public CategoriaResponseDTO toDTO(Categoria c){
        if(c == null) return null;

        CategoriaResponseDTO dto = CategoriaResponseDTO.builder()
                .idCategoria(c.getIdCategoria())
                .nombreCategoria(c.getNombreCategoria())
                .descripcion(c.getDescripcion())
                .build();
                
        return dto;
    }

    public Categoria toEntity(CategoriaRequestDTO dto){
        if(dto == null) return null;

        Categoria categoria = Categoria.builder()
                .nombreCategoria(dto.getNombreCategoria())
                .descripcion(dto.getDescripcion())
                .build();

        return categoria;
    }
    
}
