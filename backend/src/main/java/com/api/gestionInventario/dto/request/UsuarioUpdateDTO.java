package com.api.gestionInventario.dto.request;

import com.api.gestionInventario.model.Enums.RolUsuario;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter 
@NoArgsConstructor @AllArgsConstructor 
public class UsuarioUpdateDTO {
    
    @Size(max = 150)
    private String nombreUsuario;

    @Size(max = 150)
    private String apellidoUsuario;

    @Size(max = 50)
    private String username;

    @Size(max = 300)
    private String password;

    private RolUsuario rol;
}
