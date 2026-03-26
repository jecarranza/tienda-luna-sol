package com.fran.proyectomodulo4.tiendalunasol.login.usuario.service;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.ItemVentaDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.VentaDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.metodoDePago.MetodoDePago;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception.NoDataFoundException;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception.StockInsuficienteException;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.DetalleVenta;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Producto;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Venta;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.ProductRepository;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.UserRepository;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.VentaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class VentaService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final VentaRepository ventaRepository;

    public VentaService(UserRepository userRepository, ProductRepository productRepository, VentaRepository ventaRepository){
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.ventaRepository = ventaRepository;
    }

    public Venta realizarVenta(VentaDTO ventaDTO){
        String userToken = SecurityContextHolder.getContext().getAuthentication().getName();

        Usuario cajero = userRepository.findByEmail(userToken)
                .orElseThrow(() -> new NoDataFoundException("Usuario no encontrado"));

        Venta venta = new Venta();
        venta.setFechaYHora(LocalDateTime.now());
        venta.setUsuario(cajero);
        venta.setTotal(BigDecimal.ZERO);

        venta.setDetalleVentasList(new ArrayList<>());

        for (ItemVentaDTO itemVentaDTO : ventaDTO.getProductos()){
            Producto producto = productRepository.findById(itemVentaDTO.getIdProducto())
                    .orElseThrow(() -> new NoDataFoundException("No se encontro el producto"));

            if (itemVentaDTO.getCantidad() > producto.getStock()){
                throw new StockInsuficienteException("No hay suficiente Stock para el producto " + producto.getNombre());
            }

            producto.setStock(producto.getStock() - itemVentaDTO.getCantidad());

            DetalleVenta detalleVenta = new DetalleVenta();
            detalleVenta.setProducto(producto);
            detalleVenta.setCantidad(itemVentaDTO.getCantidad());
            detalleVenta.setPrecioUnitario(producto.getPrecio());
            detalleVenta.setVenta(venta);

            venta.setTotal(venta.getTotal().add(producto.getPrecio().multiply(BigDecimal.valueOf(itemVentaDTO.getCantidad()))));
            venta.getDetalleVentasList().add(detalleVenta);
        }

        venta.setMetodoDePago(ventaDTO.getMetodoDePago() != null ? ventaDTO.getMetodoDePago() : MetodoDePago.EFECTIVO);

        // 1. Si es TODO con Tarjeta (cobra comisión sobre el Total)
        if (venta.getMetodoDePago() == MetodoDePago.TARJETA && ventaDTO.getPorcentajeComision() != null && ventaDTO.getPorcentajeComision().signum() > 0) {
            BigDecimal porcentaje = ventaDTO.getPorcentajeComision().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal montoComision = venta.getTotal().multiply(porcentaje);
            venta.setTotal(venta.getTotal().add(montoComision));
        }
        // 🌟 2. Si es COMBINADO (cobra comisión SOLO sobre lo que se pagó con tarjeta)
        else if (venta.getMetodoDePago() == MetodoDePago.COMBINADO && ventaDTO.getPorcentajeComision() != null && ventaDTO.getPorcentajeComision().signum() > 0) {

            // Verificamos que React nos haya mandado cuánto pagaron con tarjeta
            if (ventaDTO.getMontoPagadoConTarjeta() != null && ventaDTO.getMontoPagadoConTarjeta().signum() > 0) {
                BigDecimal porcentaje = ventaDTO.getPorcentajeComision().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                // Multiplicamos el % solo por la fracción de la tarjeta
                BigDecimal montoComision = ventaDTO.getMontoPagadoConTarjeta().multiply(porcentaje);
                venta.setTotal(venta.getTotal().add(montoComision));
            }
        }

        return ventaRepository.save(venta);
    }

    public void eliminarVentas(){
        ventaRepository.deleteAll();
    }

    public Page<Venta> obtenerVentas(Pageable pageable){
        Page<Venta> pageVentas = ventaRepository.findAll(pageable);
        if (pageVentas.isEmpty()){
            throw new NoDataFoundException("No hay datos en la lista de ventas");
        }
        return pageVentas;
    }

    public Page<Venta> obtenerVentasPorRango(LocalDate fechaInicio, LocalDate fechaFinal, Pageable pageable){
        Page<Venta> pageVenta = ventaRepository.findByFechaYHoraBetween(fechaInicio.atTime(0,0,0), fechaFinal.atTime(23, 59, 59), pageable);
        if (pageVenta.isEmpty()){
            throw new NoDataFoundException("No hay datos con este rango de fechas");
        }
        return pageVenta;
    }
}
