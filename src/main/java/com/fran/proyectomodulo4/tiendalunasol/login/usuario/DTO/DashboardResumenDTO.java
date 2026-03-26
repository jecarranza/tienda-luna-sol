package com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Producto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.query.sql.internal.ParameterRecognizerImpl;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResumenDTO {
    private BigDecimal totalVentasHoy;
    private BigDecimal totalEfectivo;
    private BigDecimal totalTarjeta;
    private BigDecimal totalTransferencia;
    private BigDecimal totalCombinado;
    private Integer totalTicketsHoy;
    private Integer productosStockBajo;
    private List<Producto> productoList;
    private List<Producto> productosCaducadosList;
}
