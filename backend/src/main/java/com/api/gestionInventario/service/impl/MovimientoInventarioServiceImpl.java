package com.api.gestionInventario.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.gestionInventario.dto.response.MovimientoInventarioResponseDTO;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.MovimientoInventarioMapper;
import com.api.gestionInventario.model.MovimientoInventario;
import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.repository.MovimientoInventarioRepository;
import com.api.gestionInventario.service.MovimientoInventarioService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovimientoInventarioServiceImpl implements MovimientoInventarioService{
    private final MovimientoInventarioMapper mapper;
    private final MovimientoInventarioRepository repository;


    @Override
    @Transactional(readOnly = true)
    public List<MovimientoInventarioResponseDTO> get(Integer idProducto, Integer idUsuario, TipoMovimiento tipo) {
        return repository.buscar(idProducto, idUsuario, tipo).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());

    }

    @Override
    public MovimientoInventarioResponseDTO getById(Integer id) {
        
        MovimientoInventario mov = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaccion no encontrada con id: " + id));

        return mapper.toDTO(mov);
    }

}
