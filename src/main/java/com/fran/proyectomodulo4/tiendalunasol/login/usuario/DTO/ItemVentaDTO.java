package com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemVentaDTO {
    @NotNull(message = "El campo no puede estar vacio")
    @Positive(message = "Debe ser un numero positivo")
    private Long idProducto;

    @NotNull(message = "El campo no puede estar vacio")
    @Positive(message = "Debe ser un numero mayor a 0")
    private Double cantidad;
}
