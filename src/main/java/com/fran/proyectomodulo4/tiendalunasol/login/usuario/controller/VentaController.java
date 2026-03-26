package com.fran.proyectomodulo4.tiendalunasol.login.usuario.controller;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.VentaDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("api/ventas/")
public class VentaController {
    private final VentaService ventaService;

    public VentaController(VentaService ventaService){
        this.ventaService = ventaService;
    }

    @PostMapping("realizar")
    public ResponseEntity<?> realizarVenta(@Valid @RequestBody VentaDTO ventaDTO){
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.realizarVenta(ventaDTO));
    }

    @GetMapping("historial")
    public ResponseEntity<?> obtenerVentas(@PageableDefault(size = 5000, sort = "fechaYHora", direction = Sort.Direction.DESC)Pageable pageable){
        return ResponseEntity.status(HttpStatus.OK).body(ventaService.obtenerVentas(pageable));
    }

    @GetMapping("filtrar")
    public ResponseEntity<?> obtenerVentasPorFechas(@RequestParam LocalDate fechaInicio, @RequestParam LocalDate fechaFinal, @PageableDefault(sort = "fechaYHora", direction = Sort.Direction.DESC) Pageable pageable){
        return ResponseEntity.status(HttpStatus.OK).body(ventaService.obtenerVentasPorRango(fechaInicio, fechaFinal, pageable));
    }

    @DeleteMapping("eliminar-todas")
    public ResponseEntity<?> eliminarVentas(){
        ventaService.eliminarVentas();
        return ResponseEntity.status(HttpStatus.OK).body("Ventas eliminadas con exito");
    }

}
