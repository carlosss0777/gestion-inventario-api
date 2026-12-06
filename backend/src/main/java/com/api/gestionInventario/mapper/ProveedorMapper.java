package com.api.gestionInventario.mapper;

import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.request.ProveedorRequestDTO;
import com.api.gestionInventario.dto.response.ProveedorResponseDTO;
import com.api.gestionInventario.model.Proveedor;

@Component
public class ProveedorMapper {

    public ProveedorResponseDTO toDTO(Proveedor proveedor) {
        if (proveedor == null) {
            return null;
        }

        return ProveedorResponseDTO.builder()
                .idProveedor(proveedor.getIdProveedor())
                .nombreProveedor(proveedor.getNombreProveedor())
                .correo(proveedor.getCorreo())
                .telefono(proveedor.getTelefono())
                .direccion(proveedor.getDireccion())
                .build();
    }

    public Proveedor toEntity(ProveedorRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        return Proveedor.builder()
                .nombreProveedor(dto.getNombreProveedor())
                .correo(dto.getCorreo())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .build();
    }
}
