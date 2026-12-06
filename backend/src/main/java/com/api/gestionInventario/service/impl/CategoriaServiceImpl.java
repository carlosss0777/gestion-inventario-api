package com.api.gestionInventario.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.gestionInventario.dto.request.CategoriaRequestDTO;
import com.api.gestionInventario.dto.request.CategoriaUpdateDTO;
import com.api.gestionInventario.dto.response.CategoriaResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.CategoriaMapper;
import com.api.gestionInventario.model.Categoria;
import com.api.gestionInventario.repository.CategoriaRepository;
import com.api.gestionInventario.service.CategoriaService;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaMapper mapper;
    private final CategoriaRepository repository; 

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> getAll() {
        
        return repository.findByActivoTrue().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaResponseDTO getById(Integer id) {
        
        Categoria categoria = repository.findByIdCategoriaAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id: " + id));

        return mapper.toDTO(categoria);
    }

    @Override
    @Transactional 
    public CategoriaResponseDTO create(CategoriaRequestDTO dto) {
        
        if(repository.existsByNombreCategoriaAndActivoTrue(dto.getNombreCategoria())){
            throw new ResourceAlreadyExistsException("Ya existe una categoria con nombre: " + dto.getNombreCategoria());
        }

        Categoria categoria = mapper.toEntity(dto);

        Categoria guardada = repository.save(categoria);

        return mapper.toDTO(guardada);

    }

    @Override
    @Transactional
    public CategoriaResponseDTO update(Integer id, CategoriaUpdateDTO dto) {
        
        Categoria categoria = repository.findByIdCategoriaAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id: " + id));

        if(dto.getNombreCategoria() != null && !dto.getNombreCategoria().equals(categoria.getNombreCategoria())) {
            if(repository.existsByNombreCategoriaAndActivoTrueAndIdCategoriaNot(dto.getNombreCategoria(), id)){
                throw new ResourceAlreadyExistsException("Ya existe una categoria con nombre: " + dto.getNombreCategoria());
            }

            categoria.setNombreCategoria(dto.getNombreCategoria());
        }

        Categoria actualizada = repository.save(categoria);

        return mapper.toDTO(actualizada);
    }

    @Override
    @Transactional 
    public void delete(Integer id) {
        
        Categoria categoria = repository.findByIdCategoriaAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id: " + id));

        categoria.setActivo(false);

        repository.save(categoria);
    }
    
}
