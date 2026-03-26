package com.fran.proyectomodulo4.tiendalunasol.login.usuario.service;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.UserRepository;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoginService implements UserDetailsService {
    private final UserRepository userRepository;

    public LoginService(UserRepository userRepository){
        this.userRepository = userRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario user = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        List<SimpleGrantedAuthority> rolesAutorizados = List.of(new SimpleGrantedAuthority(user.getRol().name()));

        return new User(
                user.getEmail(),
                user.getPassword(),
                rolesAutorizados
        );
    }
}
