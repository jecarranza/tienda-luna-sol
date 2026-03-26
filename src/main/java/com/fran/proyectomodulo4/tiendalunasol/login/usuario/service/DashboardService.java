package com.fran.proyectomodulo4.tiendalunasol.login.usuario.service;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.DashboardResumenDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.metodoDePago.MetodoDePago;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Producto;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.ProductRepository;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.VentaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {
    private final ProductRepository productRepository;
    private final VentaRepository ventaRepository;


    public DashboardService(ProductRepository productRepository, VentaRepository ventaRepository) {
        this.productRepository = productRepository;
        this.ventaRepository = ventaRepository;
    }

    public DashboardResumenDTO resumenDTO(){

        List<Producto> productosPorAgotarse = productRepository.findByStockLessThanEqual(10.0);

        LocalDate fechaLimite = LocalDate.now().plusDays(15);

        List<Producto> productosPorCaducar = productRepository.findByFechaCaducidadLessThanEqual(fechaLimite);

        return new DashboardResumenDTO(
                ventaRepository.sumarVentasDelDia(),
                ventaRepository.sumarVentasDelDiaPorMetodo(MetodoDePago.EFECTIVO),
                ventaRepository.sumarVentasDelDiaPorMetodo(MetodoDePago.TARJETA),
                ventaRepository.sumarVentasDelDiaPorMetodo(MetodoDePago.TRANSFERENCIA),
                ventaRepository.sumarVentasDelDiaPorMetodo(MetodoDePago.COMBINADO),
                ventaRepository.contarTicketsDelDia(),
                productosPorAgotarse.size(),
                productosPorAgotarse,
                productosPorCaducar
        );
    }
}
