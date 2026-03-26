package com.fran.proyectomodulo4.tiendalunasol.login.usuario.security;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.enums.roles.Rol;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {

            System.out.println("⚠️ Admin Supremo no encontrado. Creando credenciales maestras...");

            Usuario usuario = new Usuario();
            usuario.setNombre("Francisco");
            usuario.setApellido("Carranza");
            usuario.setEmail("franciscocarranza0099@gmail.com");
            // Encriptamos la contraseña para que haga match perfecto con Spring Security
            usuario.setPassword(passwordEncoder.encode("Pancho5510"));
            usuario.setRol(Rol.ADMIN);

            userRepository.save(usuario);
            System.out.println("✅ Usuario creado con exito");

        } else {
            System.out.println("✅ El Admin Supremo ya existe en la base de datos. ¡Todo listo!");
        }
    }
}
