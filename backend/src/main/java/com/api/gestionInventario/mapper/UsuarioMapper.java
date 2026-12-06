package com.api.gestionInventario.mapper;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.api.gestionInventario.dto.request.UsuarioRequestDTO;
import com.api.gestionInventario.dto.response.UsuarioResponseDTO;
import com.api.gestionInventario.model.Usuario;

import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor 
public class UsuarioMapper {

    private final PasswordEncoder passwordEncoder;
    
    public UsuarioResponseDTO toDTO(Usuario u){
        if(u == null) return null;

        UsuarioResponseDTO dto = UsuarioResponseDTO.builder()
                .idUsuario(u.getIdUsuario())
                .nombre(u.getNombreUsuario())
                .apellido(u.getApellidoUsuario())
                .username(u.getUsername())
                .rol(u.getRol())
                .fecha_registro(u.getFechaRegistro())
                .build();

        return dto;
    }

    public Usuario toEntity(UsuarioRequestDTO dto){
        if(dto == null) return null;

        Usuario usuario = Usuario.builder()
                .nombreUsuario(dto.getNombreUsuario())
                .apellidoUsuario(dto.getApellidoUsuario())
                .username(dto.getUsername())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .rol(dto.getRol())
                .fechaRegistro(LocalDateTime.now())
                .build();

        return usuario;
    }
}
