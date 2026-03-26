package com.fran.proyectomodulo4.tiendalunasol.login.usuario.service;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.ProductoDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.categories.Categories;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception.NoDataFoundException;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception.ProductSaveException;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Producto;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    public Producto saveProduct(ProductoDTO productoDTO){
        Producto producto = new Producto();

        producto.setNombre(productoDTO.getNombre());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setStock(productoDTO.getStock());
        producto.setCodigoDeBarras(productoDTO.getCodigoDeBarras());
        producto.setFechaCaducidad(productoDTO.getFechaCaducidad());
        producto.setDescripcion(productoDTO.getDescripcion());
        producto.setCategories(productoDTO.getCategories());

        try {
            return productRepository.save(producto);
        } catch (Exception e) {
            throw new ProductSaveException("Error critico: No se pudo conectar a la base de datos. Verifique su conexion");
        }
    }

    public Page<Producto> getProducts(Pageable pageable){
            Page<Producto> productoPage = productRepository.findAll(pageable);
            if (productoPage.isEmpty()){
                throw new NoDataFoundException("No se encontraron productos");
            }else {
                return productoPage;
            }
    }

    public Producto updateProduct(Long id, ProductoDTO productoDTO){
        Producto productoExistente = productRepository.findById(id)
                .orElseThrow(() -> new NoDataFoundException("Producto con el id: " + id + " no encontrado"));

        productoExistente.setNombre(productoDTO.getNombre());
        productoExistente.setPrecio(productoDTO.getPrecio());
        productoExistente.setStock(productoDTO.getStock());
        productoExistente.setCodigoDeBarras(productoDTO.getCodigoDeBarras());
        productoExistente.setFechaCaducidad(productoDTO.getFechaCaducidad());
        productoExistente.setDescripcion(productoDTO.getDescripcion());
        productoExistente.setCategories(productoDTO.getCategories());

        return productRepository.save(productoExistente);
    }

    public void deleteProduct(Long id){
        Producto productoAEliminar = productRepository.findById(id)
                .orElseThrow(() -> new NoDataFoundException("Producto con el id: " + id + " no encontrado"));

                productRepository.delete(productoAEliminar);
    }

    public Page<Producto> buscarPorNombre(String producto, Pageable pageable){
        Page<Producto> filtro = productRepository.findByNombreContainingIgnoreCase(producto, pageable);
        if (filtro.isEmpty()){
            throw new NoDataFoundException("No se encontraron productos con este nombre");
        }
        return filtro;
    }

    public Page<Producto> buscarPorCategoria(Categories categories, Pageable pageable){
        Page<Producto> filtro = productRepository.findByCategories(categories, pageable);
        if (filtro.isEmpty()){
            throw new NoDataFoundException("No hay productos con esta categoria");
        }
        return filtro;
    }

    public Producto buscarPorCodigoDeBarras(String codigoDeBarras) {
        return productRepository.findByCodigoDeBarras(codigoDeBarras)
                .orElseThrow(() -> new NoDataFoundException("No se encontro algun producto con el codigo de barras " + codigoDeBarras));
    }
}

