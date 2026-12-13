package com.api.gestionInventario.mapper;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.request.ProductoRequestDTO;
import com.api.gestionInventario.dto.request.ProductoUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoResponseDTO;
import com.api.gestionInventario.model.Categoria;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.model.Enums.NivelStock;

@Component 
public class ProductoMapper {
    
    public ProductoResponseDTO toDTO(Producto p){
        if(p == null) return null;

        ProductoResponseDTO dto = ProductoResponseDTO.builder()
                .idProducto(p.getIdProducto())
                .nombreProducto(p.getNombreProducto())
                .categoria(p.getCategoria().getNombreCategoria())
                .precio(p.getPrecio())
                .stockActual(p.getStock())
                .stockMinimo(p.getStockMinimo())
                .nivelStock(calcularNivelStock(p.getStock(), p.getStockMinimo()))
                .descripcion(p.getDescripcion())
                .build();

        return dto;
    }

    public Producto toEntity(ProductoRequestDTO dto, Categoria categoria){
        if(dto == null) return null;

        Producto producto = Producto.builder()
                .nombreProducto(dto.getNombreProducto())
                .descripcion(dto.getDescripcion())
                .precio(dto.getPrecio())
                .categoria(categoria)
                .descripcion(dto.getDescripcion())
                .build();

        if(dto.getStock() != null){
            producto.setStock(dto.getStock());
        }
        if(dto.getStockMinimo() != null){
            producto.setStockMinimo(dto.getStockMinimo());
        }
        return producto;
    }

    public void updateEntityFromDTO(ProductoUpdateDTO dto, Producto entity){
        if(dto == null || entity == null) return;

        if(dto.getNombreProducto() != null){
            entity.setNombreProducto(dto.getNombreProducto());
        }

        if(dto.getDescripcion() != null){
            entity.setDescripcion(dto.getDescripcion());
        }
        if(dto.getPrecio() != null){
            entity.setPrecio(dto.getPrecio());
        }
        if(dto.getStockMinimo() != null){
            entity.setStockMinimo(dto.getStockMinimo());
        }
    }


    public static NivelStock calcularNivelStock(Integer stockActual, Integer stockMinimo){
        if(stockActual == null || stockActual ==0){
            return NivelStock.SIN_STOCK;
        }
        if(stockActual <= stockMinimo){
            return NivelStock.BAJO;
        }
        if(stockActual > stockMinimo * 2){
            return NivelStock.ALTO;
        }
        return NivelStock.NORMAL;
    }
}
