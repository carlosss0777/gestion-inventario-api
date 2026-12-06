package com.api.gestionInventario.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.gestionInventario.dto.request.ProveedorRequestDTO;
import com.api.gestionInventario.dto.request.ProveedorUpdateDTO;
import com.api.gestionInventario.dto.response.ProveedorResponseDTO;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.ProveedorMapper;
import com.api.gestionInventario.model.Proveedor;
import com.api.gestionInventario.repository.ProveedorRepository;
import com.api.gestionInventario.service.ProveedorService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProveedorServiceImpl implements ProveedorService {

    private final ProveedorMapper mapper;
    private final ProveedorRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorResponseDTO> getAll() {
        return repository.findByActivoTrue().stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorResponseDTO getById(Integer id) {
        Proveedor proveedor = repository.findByIdProveedorAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Proveedor no encontrado con id: " + id));

        return mapper.toDTO(proveedor);
    }

    @Override
    @Transactional
    public ProveedorResponseDTO create(ProveedorRequestDTO dto) {
        if (repository.existsByCorreo(dto.getCorreo())) {
            throw new ResourceAlreadyExistsException(
                    "Ya existe un proveedor con el correo: " + dto.getCorreo());
        }

        Proveedor proveedor = mapper.toEntity(dto);
        Proveedor guardado = repository.save(proveedor);

        return mapper.toDTO(guardado);
    }

    @Override
    @Transactional
    public ProveedorResponseDTO update(Integer id, ProveedorUpdateDTO dto) {
        Proveedor proveedor = repository.findByIdProveedorAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Proveedor no encontrado con id: " + id));

        if (dto.getCorreo() != null && !dto.getCorreo().equals(proveedor.getCorreo())) {
            if (repository.existsByCorreoAndIdProveedorNot(dto.getCorreo(), id)) {
                throw new ResourceAlreadyExistsException(
                        "Ya existe un proveedor con el correo: " + dto.getCorreo());
            }
            proveedor.setCorreo(dto.getCorreo());
        }

        if (dto.getNombreProveedor() != null) {
            proveedor.setNombreProveedor(dto.getNombreProveedor());
        }
        if (dto.getTelefono() != null) {
            proveedor.setTelefono(dto.getTelefono());
        }
        if (dto.getDireccion() != null) {
            proveedor.setDireccion(dto.getDireccion());
        }

        Proveedor actualizado = repository.save(proveedor);
        return mapper.toDTO(actualizado);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Proveedor proveedor = repository.findByIdProveedorAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Proveedor no encontrado con id: " + id));

        proveedor.setActivo(false);
        repository.save(proveedor);
    }
}
