package com.api.gestionInventario.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorUpdateDTO {

    @Size(max = 150)
    @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar vacío")
    private String nombreProveedor;

    @Email(message = "El correo debe tener un formato válido")
    @Size(max = 100)
    @Pattern(regexp = ".*\\S.*", message = "El correo no puede estar vacío")
    private String correo;

    @Size(max = 9)
    @Pattern(regexp = ".*\\S.*", message = "El teléfono no puede estar vacío")
    private String telefono;

    @Size(max = 150)
    @Pattern(regexp = ".*\\S.*", message = "La dirección no puede estar vacía")
    private String direccion;
}
