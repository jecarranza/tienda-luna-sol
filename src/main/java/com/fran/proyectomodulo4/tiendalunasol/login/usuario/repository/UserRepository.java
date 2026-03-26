package com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

}
