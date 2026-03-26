package com.fran.proyectomodulo4.tiendalunasol.login.usuario.security;

import com.fran.proyectomodulo4.tiendalunasol.login.usuario.service.LoginService;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@EnableWebSecurity
@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter authenticationFilter;
    private final LoginService loginService;

    public SecurityConfig(JwtAuthenticationFilter authenticationFilter, LoginService loginService){
        this.authenticationFilter = authenticationFilter;
        this.loginService = loginService;
    }
    //definimos la regla de como debe estar encriptado
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    //metodo que sabe como validar a un usuario
    @Bean
    public AuthenticationProvider authenticationProvider(){
        //este vendria siendo el componente encargado de procesar la solicitud de inicio de sesion, donde compara las credenciales que introduce el usuario y las almacenadas en sistema
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        //le indicamos al provedor de donde debe sacar los datos del usuario, donde nuestro loginService ya deberia tener implementada la interfaz de UserDetailsService
        provider.setUserDetailsService(loginService);
        //se define el algoritmo para verificar la contraseña, donde hashea la contraseña iongresada y valida si coincide con la DB
        provider.setPasswordEncoder(passwordEncoder());
        //simplemente retornamos el objeto ya configurado
        return provider;
    }

    //metodo encargado de orquestar todo el proceso

    @SneakyThrows //es una forma mas limpia para manejar la exception de getAuthenticationManager() en vez de un throws o un try - catch
    @Bean //indica a spring que el objeto retornado debe ser registrado como un bean para lograr inyectar el AuthenticationManager en otros lugares como el end point del login o el mismo filtro de Jwt
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration){//es un objeto que spring ya inyecta automaticamente y contiene toda la config que ya hemos definido anteriormente
        // este metodo obtiene el manejador de autenticacion ya configurado por spring basandose en reglas ya definidas antes en otros metodos
        return configuration.getAuthenticationManager();
    }

    @SneakyThrows
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity){
        httpSecurity
                /// primero realizamos la desactivacion de csrf ya que no usamos cookies
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                /// despues desactivamos los formularios de login, ya que mandaremos formatos personalizados como json y jwt
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                /// iniciamos configurando quien tiene permitido realizar ciertas peticiones y quien no
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/recuperar-password").permitAll()
                        .requestMatchers("/auth/**", "/error").permitAll() // permite el acceso siempre y cuando la ruta comience con /auth/(login o register)
                        .requestMatchers("/admin/products/get_products", "/admin/products/buscar_nombre", "/admin/products/buscar_categoria", "/admin/products/buscar_codigo/{codigo}").hasAnyAuthority("ADMIN", "CAJERO")
                        .requestMatchers("/admin/**").hasAuthority("ADMIN")// solo permite acceso para los que tengan el rol de admin y su ruta comience por /admin/
                        .requestMatchers("/api/ventas/**").hasAnyAuthority("ADMIN", "CAJERO")
                        /// de lo contrario para cualquier otra peticion necesitamos al usuario identificado
                        .anyRequest()
                        .authenticated()
                )
                /// configura nuestra app para que no guarde estado en el servidor y esto es vital ya que cada peticion debe llevar su propia solicitud
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                /// conecta con nuestro provedor de identificacio que definimos antes para que haga su validacion correspondiente en nuestra DB y encoder
                .authenticationProvider(authenticationProvider())
                /// le indicamos a security que no realice su filtro propio, si no mas bien que realiuce el nuestro personalizado para que valide el token
                .addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return httpSecurity.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 1. Permitir al Frontend (React)
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
        // 2. Permitir métodos HTTP (GET, POST, etc.)
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 3. Permitir cabeceras (como Authorization para el Token)
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        // 4. Permitir enviar credenciales/cookies (opcional, pero recomendado)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Aplica a TODAS las rutas
        return source;
    }

}
