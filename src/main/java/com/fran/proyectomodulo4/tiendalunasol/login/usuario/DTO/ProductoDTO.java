package com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.categories.Categories;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductoDTO {
    @NotBlank(message = "El campo nombre es obligatorio")
    private String nombre;

    @NotNull(message = "El campo precio es obligatorio")
    @Positive(message = "Debe ser un numero mayor a 0")
    private BigDecimal precio;

    @NotNull(message = "El campo stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Double stock;

    private String codigoDeBarras;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaCaducidad;


    private String descripcion;

    @NotNull(message = "El campo categoria es obligatoria")
    private Categories categories;
}
