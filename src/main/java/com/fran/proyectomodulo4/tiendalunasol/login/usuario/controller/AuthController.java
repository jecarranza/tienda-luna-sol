package com.fran.proyectomodulo4.tiendalunasol.login.usuario.controller;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.AuthResponseDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.DTO.UsuarioDTO;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.model.Usuario;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.repository.UserRepository;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.security.JwtUtil;
import com.fran.proyectomodulo4.tiendalunasol.login.usuario.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final UserService userService;

        public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserRepository userRepository, UserService userService){
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.userService = userService;
        }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UsuarioDTO usuarioDTO){

        Authentication authentication = authenticationManager ///  y llamamos a la interfaz authentication para buscar al usuario en la DB y hashea la contraseña recibida y la compara
                .authenticate(new UsernamePasswordAuthenticationToken(usuarioDTO.getEmail(), usuarioDTO.getPassword())); /// para este punto crea un objeto temporal con el usuario y contraseña que el usuario envio en el json y esto lo manejamos mediante un DTO

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // donde al hacer el cast podemos tener acceso al nombre de usuario, usu permisos, y su estado
        Usuario usuario = userRepository.findByEmail(usuarioDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado en la DB")); ///sirve para obtener el objeto que representa nuestro usuario en el sistema

        Map<String, Object> extraClaims = new HashMap<>();

        extraClaims.put("nombre", usuario.getNombre());
        extraClaims.put("rol", usuario.getRol().name());

        String token = jwtUtil.generateToken(extraClaims, userDetails);/// aqui toma la informacion del usuario, su email, roles, password, etc, y lo empaqueta en una cadena de texto cifrada y firmada con ayuda de nuestro jwt

        return ResponseEntity.ok(new AuthResponseDTO(token));///y devolvemos el token como se realiza en la industria para darle como significado al usuario que tiene permiso de acceso
    }

    @PostMapping("/recuperar-password")
    public ResponseEntity<?> recuperarPassword(@RequestParam("email") String email){
            userService.recuperarPassword(email);
            return ResponseEntity.status(HttpStatus.OK).body(Collections.singletonMap("mensaje", "Correo enviado con exito a" + email));
    }

    @GetMapping("/mi-perfil")
    public ResponseEntity<?> perfil(Authentication authentication){
            String email = authentication.getName();
            return ResponseEntity.status(HttpStatus.OK).body(userService.obtenerMiPerfil(email));
    }
}
