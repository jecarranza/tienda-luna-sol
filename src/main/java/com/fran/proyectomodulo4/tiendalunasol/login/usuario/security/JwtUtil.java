package com.fran.proyectomodulo4.tiendalunasol.login.usuario.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    //siempre nuestra llave secreta debe ser privada, por lo que tenemos que usar la encapsulacion para que no quede expuesta ante mas clases
    //ademas nuestra llave secreta se recomienda que sea mas de 256 bits es decir (32 caracteres) y que este codificada en BASE64
    @Value("${jwt.secret}")
    private String SECRET_KEY;

    private SecretKey getSignInKey(){
        //la indicacion en este punto es que sea decodificada nuestra llave secreta desde su formato BASE64
        byte[] keyArray = Decoders.BASE64.decode(SECRET_KEY);

        //para este punto le estamos indicando que genere y retorne la clave HMAC-SHA para firmar o verificar el token
        return Keys.hmacShaKeyFor(keyArray);
    }

    public String generateToken(Map<String, Object> extraData, UserDetails userDetails){

        return Jwts.builder() // la inicializacion del token
                .setClaims(extraData) // aqui podemos meter datos extra que requerimos para la generacion del token como por ejemplo el id o el mismo Rol
                .setSubject(userDetails.getUsername()) // aqui va el identificador oficial es decir puede ser un usuario en especifico o el email
                .setIssuedAt(new Date())// la fecha donde se genera el token
                .setExpiration(new Date(System.currentTimeMillis() + (1000 * 60 * 60 * 24))) /* fecha de expiracion del mismo en un rango de 24hrs y es de
                suma importancia anotarlo con el metodo currentTimeMillis() para indicar que hablamos de fecha actual no desde 1970 */
                .signWith(getSignInKey(), SignatureAlgorithm.HS256) //aqui es donde hacemos la firma digitalmente con nuestra llave secreta mediante un algoritmo HS265
                .compact();// simplemente es para que compacte todo en un string unico final
    }

    // este es un metodo sobrecargado pero entra si en dado caso no se agregan datos extras al token
    public String generateToken(UserDetails userDetails){
        return generateToken(new HashMap<>(), userDetails);
    }

    //Este metodo sera nuestro metodo lector de los boletos de nuestra impresora
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()// similar como si fueramos a crear un boleto pero como vamos a leer usamos en ves de builder() usamos parserBuilder
                .setSigningKey(getSignInKey())// seteamos con nuestra llave secreta, para verificar la coincidencia
                .build()// que construya
                .parseClaimsJws(token)// parsea
                .getBody();// obtiene el cuerpo
    }

    //este sera nuestro metodo para que accedan las demas clases externas, donde se ejecutara a extractAllClaims para extraer el usuario que intente entrar en ese momento
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver){
        // usamos la interfaz Claims donde se estara colocando el token y la funcion
        final Claims claims = extractAllClaims(token);
        // retornamos el resultado del claims
        return claimsResolver.apply(claims);
    }
    // aqui lo que indicamos es que requerimos extraer el usuario y con ayuda del getSubject le decimos que del token extraiga el usuario y lo retorne
    public String extractUsername(String token){
        return extractClaim(token, Claims::getSubject);
    }

    // metodo para extraer del token la fecha, para saber si continua vigente el boleto o no
    public Date extractExpiration(String token){
        return extractClaim(token, Claims::getExpiration);
    }

    //sera booleano ya que nos devolvera un true o false (true si ya caduco, o false si sigue vigente)
    private boolean isExpiredToken(String token){
        //le pedimos que extraiga la fecha del mismo token
        Date fechaExpiracion = extractExpiration(token);
        //creamos siempre la fecha de ahora para saber la actualidad
        Date fechaAhora = new Date();
        //y realizamos la comparacion de si la fecha del token es antes que la fecha de ahora y retornara el resultado
        return fechaExpiracion.before(fechaAhora);

    }

    // es la validacion si el token corresponde al mismo usuario y si sigue vigente, es doble protocolo de validacion
    public boolean isTokenValid(String token, UserDetails userDetails){
        //extraemos el usuario del token
        String usernameValid = extractUsername(token);
        // realizamos la validacion si coinciden ambas partes si los usuarios son iguales y si el token sigue vigente devuelve true
        return usernameValid.equals(userDetails.getUsername()) && !isExpiredToken(token);
    }

}
