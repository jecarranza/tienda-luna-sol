package com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.metodoDePago.MetodoDePago;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Venta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    Page<Venta> findByFechaYHoraBetween(LocalDateTime fechaYHoraAfter, LocalDateTime fechaYHoraBefore, Pageable pageable);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE DATE(v.fechaYHora) = CURRENT_DATE")
    BigDecimal sumarVentasDelDia();

    @Query("SELECT COUNT(v) FROM Venta v WHERE DATE(v.fechaYHora) = CURRENT_DATE")
    Integer contarTicketsDelDia();

    // 🌟 NUEVA CONSULTA: Suma las ventas del día filtrando por el método de pago
    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE DATE(v.fechaYHora) = CURRENT_DATE AND v.metodoDePago = :metodo")
    BigDecimal sumarVentasDelDiaPorMetodo(@Param("metodo") MetodoDePago metodo);
}
