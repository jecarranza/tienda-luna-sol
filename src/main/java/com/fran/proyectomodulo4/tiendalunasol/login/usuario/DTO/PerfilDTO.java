package com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.roles.Rol;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PerfilDTO {
    private String nombre;
    private String apellido;
    private String email;
    private Rol rol;
    private String fotoPerfil;
}
