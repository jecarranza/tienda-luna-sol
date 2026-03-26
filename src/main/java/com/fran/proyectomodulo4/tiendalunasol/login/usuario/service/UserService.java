package com.fran.proyectomodulo4.tiendalunasol.login.usuario.service;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.PerfilDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.RegistroUsuarioDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception.NoDataFoundException;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception.UserUpdateException;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.UserRepository;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception.UserRegistrationException;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class  UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }
//Metodo encargado para la creacion de usuarios nuevos ya sean admins o cajeros donde solo el admin puede hacer dicha accion
    public Usuario saveNewUser(RegistroUsuarioDTO registroUsuarioDTO){

        Usuario usuario = new Usuario();

        usuario.setNombre(registroUsuarioDTO.getNombre());
        usuario.setApellido(registroUsuarioDTO.getApellido());
        usuario.setEmail(registroUsuarioDTO.getEmail());
        usuario.setPassword(passwordEncoder.encode(registroUsuarioDTO.getPassword())); //nos ayudara a codificar la contraseña del usuario como medida de seguridad
        usuario.setRol(registroUsuarioDTO.getRol());

        try {

        return userRepository.save(usuario);

        }catch (Exception e){
            throw new UserRegistrationException("Error critico: No se pudo conectar a la base de datos. Verifique su conexion");
        }
    }
//Metodo encargado para obtener un listado de usuarios
    public Page<Usuario> getUsers(Pageable pageable){
        Page<Usuario> usuarioPageable = userRepository.findAll(pageable);

        if (usuarioPageable.isEmpty()) {
            throw new NoDataFoundException("No se encontraron usuarios");
        }else {
            return usuarioPageable;
        }
    }

//Metodo para la modificacion de usuarios mediante id
    public Usuario updateUserById(Long id, RegistroUsuarioDTO usuarioDTO){
        Usuario usuarioExistente = userRepository.findById(id)
                .orElseThrow(() -> new UserUpdateException("Error critico: No se pudo conectar a la base de datos o no existe el usuario con el id: " + id));

        usuarioExistente.setNombre(usuarioDTO.getNombre());
        usuarioExistente.setApellido(usuarioDTO.getApellido());
        usuarioExistente.setEmail(usuarioDTO.getEmail());

        if (usuarioDTO.getPassword() != null && !usuarioDTO.getPassword().isEmpty()){
            usuarioExistente.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));
        }
        usuarioExistente.setRol(usuarioDTO.getRol());

        return userRepository.save(usuarioExistente);
    }
//Metodo para eliminar a un usuario mediante id
    public void deleteUserById(Long id){
        Usuario usuarioAEliminar = userRepository
                .findById(id).orElseThrow(() -> new NoDataFoundException("Usuario no encontrado con el id: " + id));

        userRepository.delete(usuarioAEliminar);
    }

    public PerfilDTO obtenerMiPerfil(String email){
        return userRepository.findByEmail(email)
                .map(usuario -> new PerfilDTO(
                        usuario.getNombre(),
                        usuario.getApellido(),
                        usuario.getEmail(),
                        usuario.getRol(),
                        usuario.getFotoPerfil()
                ))
                .orElseThrow(() -> new NoDataFoundException("Error al obtener perfil del usuario"));
    }

    public void recuperarPassword(String email){
        Usuario buscarUsuario = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoDataFoundException("Usuario no encontrado con el email " + email));

        String passwordAleatorio = UUID.randomUUID().toString().substring(0, 8);

        buscarUsuario.setPassword(passwordEncoder.encode(passwordAleatorio));

        userRepository.save(buscarUsuario);

        emailService.enviarCorreo(email, "Contraseña temporal TiendaLunaSol",
                "Hola, tu nueva contraseña temporal es: " + passwordAleatorio + ". Te recomendamos cambiarla al iniciar sesión.");
    }
}
