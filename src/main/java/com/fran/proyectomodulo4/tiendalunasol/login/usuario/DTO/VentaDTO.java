package com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.metodoDePago.MetodoDePago;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.DetalleVenta;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VentaDTO {
    @Valid
    @NotEmpty(message = "El carrito de compras no puede estar vacio")
    private List<ItemVentaDTO> productos;
    private MetodoDePago metodoDePago;
    private BigDecimal porcentajeComision;
    private BigDecimal montoPagadoConTarjeta;
}
