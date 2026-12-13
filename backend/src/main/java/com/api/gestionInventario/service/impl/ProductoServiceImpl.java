package com.api.gestionInventario.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.gestionInventario.dto.request.ProductoRequestDTO;
import com.api.gestionInventario.dto.request.ProductoUpdateDTO;
import com.api.gestionInventario.dto.response.ProductoResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.ProductoMapper;
import com.api.gestionInventario.model.Categoria;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.repository.CategoriaRepository;
import com.api.gestionInventario.repository.ProductoRepository;
import com.api.gestionInventario.service.ProductoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository repository;
    private final ProductoMapper mapper;
    private final CategoriaRepository categoriaRepository;


    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> getAll() {
        
        return repository.findByActivoTrue().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDTO getById(Integer id) {
        
        Producto producto = repository.findByIdProductoAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
        
        return mapper.toDTO(producto);
    }

    @Override
    @Transactional
    public ProductoResponseDTO create(ProductoRequestDTO dto) {
        
        Categoria categoria = categoriaRepository.findByIdCategoriaAndActivoTrue(dto.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + dto.getIdCategoria()));

        if (repository.existsByNombreProducto(dto.getNombreProducto())) {
            throw new ResourceAlreadyExistsException("Ya existe un producto con el nombre: " + dto.getNombreProducto());
        }

        Producto producto = mapper.toEntity(dto, categoria);
        
        Producto saved = repository.save(producto);

        return mapper.toDTO(saved);
    }

    @Override
    @Transactional
    public ProductoResponseDTO update(Integer id, ProductoUpdateDTO dto) {
        
        Producto producto = repository.findByIdProductoAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        Categoria categoria = null;
        if (dto.getIdCategoria() != null) {
            categoria = categoriaRepository.findByIdCategoriaAndActivoTrue(dto.getIdCategoria())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Categoría no encontrada con ID: " + dto.getIdCategoria()));
        }

        mapper.updateEntityFromDTO(dto, producto);

        if (categoria != null) {
            producto.setCategoria(categoria);
        }

        Producto updated = repository.save(producto);

        return mapper.toDTO(updated);

    }

    @Override
    @Transactional
    public void delete(Integer id) {

        Producto producto = repository.findByIdProductoAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        producto.setActivo(false);
        repository.save(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> consultarStockBajo() {
        return repository.findProductosConStockBajo()
                .stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }
    

}
