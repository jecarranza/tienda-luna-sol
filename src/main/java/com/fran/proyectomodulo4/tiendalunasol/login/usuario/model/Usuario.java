package com.fran.proyectomodulo4.tiendalunasol.login.usuario.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.roles.Rol;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*anotaciones para generar getters y setters, constructor con atributos y sin atributos*/
@Data
@AllArgsConstructor
@NoArgsConstructor
//entidad para que spring sepa que trabajaremos con base de datos
@Entity
//indicamos el nombre de la tabla con la que estaremos trabajando
@Table(name = "Usuarios")
public class Usuario {
    /* realizamos la creacion del id de forma automatica y en secuencia de uno en uno
     asi mismo le indicamos el nombre de como se encuentra en la columna, marcamos
     que es un dato unico y que no puede quedar en null */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cajero", unique = true, nullable = false)
    Long idCajero;
    /* usamos una anotacion de seguridad para indicar que x campo no puede estar vacio,
    esto con un mensaje personalizado, junto con el nombre de la columna que se hace referencia
    que no puede estar en null, y tiene un rango de hasta 100 caracteres */
    @NotBlank(message = "El nombre no puede estar vacio")
    @Column(name = "nombre", nullable = false, length = 100)
    String nombre;
    @NotBlank(message = "El apellido no puede estar vacio")
    @Column(name = "apellido", unique = false, nullable = false)
    String apellido;

    /*se usan las mismas anotaciones para indicar que el campo no puede estar vacio,
    asi como indicando el nombre de la columna a la que se hace referencia, que es un dato unico
    y que no puede ser null, */ /** pero la nueva anotacion llamada @Email nos ayuda a asegurarnos
    de que el usuario este colocando un email correcto y valido, de lo contrario sera rechasado*/

    @NotBlank(message = "El email no puede estar vacio y es un campo obligatorio")
    @Email(message = "El formato de correo electronico es incorrecto")
    @Column(name = "email", unique = true, nullable = false)
    String email;


    @NotBlank(message = "La contraseña no puede estar vacia")
    @Column(name = "password", length = 200)
    @JsonIgnore
    String password;

    @NotNull(message = "El rol no puede estar vacio")
    @Column(name = "Rol", nullable = false)
    @Enumerated(EnumType.STRING)
    Rol rol;

    @Column(name = "foto_perfil", columnDefinition = "TEXT")
    private String fotoPerfil;
}
