package com.fran.proyectomodulo4.tiendalunasol.login.usuario.controller;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.ProductoDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.categories.Categories;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/products")
public class ProductController {
    private final ProductService productService;

    ProductController(ProductService productService){
        this.productService = productService;
    }

    @PostMapping("/save_product")
    public ResponseEntity<?> saveProduct(@Valid @RequestBody ProductoDTO producto){
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.saveProduct(producto));
    }

    @GetMapping("/get_products")
    public ResponseEntity<?> getProducts(@PageableDefault(size = 5000, sort = "idProductos", direction = Sort.Direction.ASC) Pageable pageable){
        return ResponseEntity.status(HttpStatus.OK).body(productService.getProducts(pageable));
    }

    @GetMapping("/buscar_nombre")
    public ResponseEntity<?> getProductsByNombre(@RequestParam String nombre,@PageableDefault(sort = "nombre") Pageable pageable){
        return ResponseEntity.status(HttpStatus.OK).body(productService.buscarPorNombre(nombre, pageable));
    }

    @GetMapping("/buscar_categoria")
    public ResponseEntity<?> getProductsByCategories(@RequestParam Categories categories, @PageableDefault Pageable pageable){
        return ResponseEntity.status(HttpStatus.OK).body(productService.buscarPorCategoria(categories, pageable));
    }

    @GetMapping("/buscar_codigo/{codigo}")
    public ResponseEntity<?> getProductsByCode(@PathVariable String codigo){
        return ResponseEntity.status(HttpStatus.OK).body(productService.buscarPorCodigoDeBarras(codigo));
    }

    @PutMapping("/update_products/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductoDTO productoDTO){
        return ResponseEntity.status(HttpStatus.OK).body(productService.updateProduct(id, productoDTO));
    }

    @DeleteMapping("/delete_product/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id){
        productService.deleteProduct(id);
        return ResponseEntity.status(HttpStatus.OK).body("Producto con el id: " + id + " eliminado con éxito");
    }
}
