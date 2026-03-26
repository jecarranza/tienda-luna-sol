package com.fran.proyectomodulo4.tiendalunasol.login.usuario.model;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.metodoDePago.MetodoDePago;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/*al igual que las anteriores entidades hacemos la creacion del mismo para getters y setters con constructores con y sin atriburtos*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "ventas")
public class Venta {
    //generamos el id automaticamente y le especificamos la columna
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ventas")
    private Long id;

    @NotNull(message = "la fecha es obligatoria, no lo puedes dejar vacio")
    @Column(name = "fecha_y_hora_de_la_venta", nullable = false)
    private LocalDateTime fechaYHora;

    @Column(name = "total_de_la_venta")
    private BigDecimal total;

    //la cantidad exacta del monto completo de la venta realizada la cual tiene un enlace a la clase usuario para saber quien fue el responsable
    @ManyToOne(targetEntity = Usuario.class)
    @JoinColumn(name = "id_cajero")
    private Usuario usuario;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalleVentasList;

    @Column(name = "metodo_de_pago", length = 50)
    @Enumerated(value = EnumType.STRING)
    private MetodoDePago metodoDePago;
}
