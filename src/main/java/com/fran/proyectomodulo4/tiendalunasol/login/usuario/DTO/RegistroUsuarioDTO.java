package com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.roles.Rol;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistroUsuarioDTO {
    @NotBlank(message = "El campo nombre es obligatorio")
    String nombre;

    @NotBlank(message = "El campo apellido es obligatorio")
    String apellido;

    @NotBlank(message = "El campo email es obligatorio")
    @Email(message = "El formato de correo electronico es incorrecto")
    String email;

    @NotBlank(message = "El campo password es obligatorio")
    String password;

    @NotNull(message = "El campo rol es obligatorio")
    Rol rol;
}
