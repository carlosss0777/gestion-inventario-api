package com.api.gestionInventario.dto.response;

import java.time.LocalDateTime;

import com.api.gestionInventario.model.Enums.RolUsuario;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter 
@NoArgsConstructor @AllArgsConstructor 
@Builder 
public class UsuarioResponseDTO {
    private Integer idUsuario;

    private String nombre;

    private String apellido;

    private String username;

    private RolUsuario rol;

    private LocalDateTime fecha_registro;
}
