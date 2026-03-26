package com.fran.proyectomodulo4.tiendalunasol;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.TimeZone;

@SpringBootApplication
public class TiendaLunaSolApplication {

    public static void main(String[] args) {
        SpringApplication.run(TiendaLunaSolApplication.class, args);


    }
    @PostConstruct
    public void init(){
        TimeZone.setDefault(TimeZone.getTimeZone("America/Mexico_City"));
    }
}
