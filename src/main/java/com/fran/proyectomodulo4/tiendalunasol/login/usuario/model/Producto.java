package com.fran.proyectomodulo4.tiendalunasol.login.usuario.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.categories.Categories;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/*Entidad de productos a la venta de la misma tienda*/
/*Usamos anotaciones para reducir codigo, donde ya se realiza la creacion de
getters y setters, asi como constructores con y sin atributos*/
@Data
@AllArgsConstructor
@NoArgsConstructor
// le mencionamos a spring que sera una entidad y el nombre especifico de la tabla relacionada
@Entity
@Table(name = "Productos")
public class Producto {
    /*le damos la indicacacion que sera el id y sera auto incrementable de 1 en 1*/
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_productos")
    @JsonProperty("id_productos")
    private Long idProductos;

    /*indicamos que el nombre no puede estar vacio y colocamos las especificaciones de el nombre de la columna
    relacionada, la longitud de caracteres para el campo y que no puede estar vacio*/
    @NotBlank(message = "El campo nombre no puede estar vacio")
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @NotNull(message = "El precio del producto no puede estar vacio")
    @Positive(message = "el numero no pueder ser negativo")
    @Column(name = "precio", nullable = false)
    private BigDecimal precio;

    @Column(name = "codigoDeBarras", unique = true)
    private String codigoDeBarras;

    //para el actualizado del stock a la hora de disminuir x cantidad de productos al momento de la compra
    @Column(name = "stock")
    @NotNull(message = "El numero de stock no puede estar vacio")
    private Double stock;

    //para insertar la fecha de caducidad de algun producto que lo requiera y esto para tener un mejor control en el stock
    @Column(name = "fecha_de_caducidad")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaCaducidad;

    //para alguna descripcion del producto que se llegue a requerir
    @Column(name = "descripcion")
    private String descripcion;

    //para colocar alguna de las categorias disponibles
    @Column(name = "categoria", nullable = false)
    @Enumerated(value = EnumType.STRING)
    private Categories categories;
}
