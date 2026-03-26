package com.fran.proyectomodulo4.tiendalunasol.login.usuario.security;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.service.LoginService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final LoginService loginService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, LoginService loginService){
        this.jwtUtil = jwtUtil;
        this.loginService = loginService;
    }
    /*Comenzaremos creando este metodo el cual es perteneciente a la clase abstracta OncePerRequestFilter, este sera el encargado para
    para manejar las peteciciones http ya que necesitamos que este guardia de seguridad pueda verificar la autenticacion del usuario
    mediante jwt y esto debe ser antes de que pase a los endPoints (controlador)*/
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // le damos el valor a nuestra variable con el encabezado authorization para que sepa el guardia que necesitamos este resultado del jwt
        String authHeader = request.getHeader("Authorization");
        // iniciamos con una condicional que dice (si authHeader es diferente de null y si el valor comienza con "Bearer "entonces puede continuar)
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
         // manipulamos el valor del header recortando los primeros 7 caracteres y guardandolo en una nueva variable
         String token = authHeader.substring(7);
         // y ahora en una nueva variable guardamos el usuario del token el cual ya se encarga de extraerlo nuestro metodo de jwtUtil
         String email = jwtUtil.extractUsername(token);
         /* en esta condicional lo que verificamos es que si el email es diferente de null significa que si encontro el usuario nuestro metodo
         extractUsername de lo contrario significa que no ha sido encontrado su usuario simplemente por que no ha sido autenticado aun,
         a la vez queremos saber que no sea un usuario que ya habia sido autenticado anteriormente ya que si ya lo esta no tiene caso volver
         a realizar el proceso de validacion*/
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // verificamos que el usuario si exista en nuestra DB
                UserDetails userDetails = loginService.loadUserByUsername(email);
                /* usamos nuestro jwtUtil para verificar que el token sea valido y vigente por lo que hay que recordar que nos devuelve un booleano es lo que
                nmos permitira avanzar en esta condicional, pasamos los parametros que es el del mismo token y de userDetails*/
                if (jwtUtil.isTokenValid(token, userDetails)) {
                /*aqui realizamos la creacion del objeto de identidad oficial de security, los parametros que le pasamos son userDetails que es donde contiene
                la info del usuario como(usuario, contraseña, etc) el siguiente campo que se deja en null, generalmente iria la contraseña pero claro que por seguridad
                no se deja expuesta por lo que eso ya se realiza en otro proceso interior, el tercer parametro son los roles o permisos que tiene el usuario autenticado*/
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    /*aqui agregamos info extra de la peticion htto del cliente como direccion ip y el id de la sesion*/
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    /*a partir de esta linea el usuario ya esta totalmente autenticado y security ya lo concidera con una sesion valida ante cualquier end point
                    y claro dependiendo de los roles o permisos que tenga el usuario*/
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
