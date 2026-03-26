package com.fran.proyectomodulo4.tiendalunasol.login.usuario.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Importa esto: org.springframework.web.bind.MethodArgumentNotValidException
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {

        Map<String, Object> response = new HashMap<>();
        response.put("fecha", LocalDateTime.now());
        response.put("estado", "ERROR_VALIDACION");

        // Aquí viene la magia: Extraemos CADA campo que falló
        Map<String, String> errores = new HashMap<>();

        // Recorremos la lista de errores que trae la excepción
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String nombreCampo = ((FieldError) error).getField(); // Ej: "precio"
            String mensajeError = error.getDefaultMessage(); // Ej: "Debe ser mayor a 0"
            errores.put(nombreCampo, mensajeError);
        });

        response.put("detalles", errores); // Agregamos el mapa de errores al JSON final

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(UserRegistrationException.class)
    public ResponseEntity<Map<String, Object>> userRegistrationException(UserRegistrationException userRegistrationException){

        Map<String, Object> messages = new HashMap<>();

        messages.put("fecha", LocalDateTime.now());
        messages.put("error", userRegistrationException.getMessage());
        messages.put("estado", "ERROR DEL REGISTRO");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(messages);
    }

    @ExceptionHandler(ProductSaveException.class)
    public ResponseEntity<Map<String, Object>> productSaveException(ProductSaveException productSaveException){
        Map<String, Object> messages = new HashMap<>();

        messages.put("fecha", LocalDateTime.now());
        messages.put("error", productSaveException.getMessage());
        messages.put("estado", "ERROR DEL GUARDADO DEL PRODUCTO");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(messages);
    }

    @ExceptionHandler(NoDataFoundException.class)
    public ResponseEntity<Map<String, Object>> noDataFoundException(NoDataFoundException noDataFoundException){
        Map<String, Object> messages = new HashMap<>();

        messages.put("fecha", LocalDateTime.now());
        messages.put("error", noDataFoundException.getMessage());
        messages.put("estado", "LA LISTA NO TIENE DATOS AUN");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(messages);
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<Map<String, Object>> stockInsuficienteException(StockInsuficienteException stockInsuficienteException){
        Map<String, Object> messages = new HashMap<>();

        messages.put("fecha", LocalDateTime.now());
        messages.put("error", stockInsuficienteException.getMessage());
        messages.put("estado", "EL STOCK ES INSUFICIENTE");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(messages);
    }

    @ExceptionHandler(UserUpdateException.class)
    public ResponseEntity<Map<String, Object>> userUpdateException(UserUpdateException userUpdateException){
        Map<String, Object> messages = new HashMap<>();

        messages.put("fecha", LocalDateTime.now());
        messages.put("error", userUpdateException.getMessage());
        messages.put("estado", "Error al actualizar el usuario");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(messages);
    }
}
