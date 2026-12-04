package com.api.gestionInventario.dto.request;

import com.api.gestionInventario.model.Enums.RolUsuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class UsuarioRequestDTO {
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    private String nombreUsuario;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 150)
    private String apellidoUsuario;

    @NotBlank(message = "El username es obligatirio")
    @Size(max = 50)
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(max = 300)
    private String password;

    @NotNull(message = "El rol es obligatorio")
    private RolUsuario rol;

}
