package com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.categories.Categories;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Producto, Long> {
    Page<Producto> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    List<Producto> findByStockLessThanEqual(Double stockMinimo);

    Page<Producto> findByCategories(Categories categories, Pageable pageable);

    Optional<Producto> findByCodigoDeBarras(String codigoDeBarras);

    List<Producto> findByFechaCaducidadLessThanEqual(LocalDate localDate);
}
