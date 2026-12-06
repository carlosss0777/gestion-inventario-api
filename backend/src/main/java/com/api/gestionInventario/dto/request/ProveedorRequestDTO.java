package com.api.gestionInventario.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorRequestDTO {

    @NotBlank(message = "El nombre del proveedor es obligatorio")
    @Size(max = 150)
    private String nombreProveedor;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo debe tener un formato válido")
    @Size(max = 100)
    private String correo;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 9)
    private String telefono;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 150)
    private String direccion;
}
