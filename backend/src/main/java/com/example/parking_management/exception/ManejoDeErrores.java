package com.example.parking_management.exception;

import com.example.parking_management.cuenta.dominio.PagoNoPermitidoException;
import com.example.parking_management.cuenta.dominio.PrecioNoPermitidoException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// Traduce los errores de la API a un código y un mensaje en español, sin traza (RNF-16, RNF-19).
@RestControllerAdvice
public class ManejoDeErrores {

    public record ErrorResponse(String message, Map<String, String> campos) {
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> datosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> campos.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErrorResponse("Datos inválidos", campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> cuerpoIlegible() {
        return ResponseEntity.badRequest().body(new ErrorResponse("El cuerpo de la petición no se puede leer", null));
    }

    // RF-32: clave mala, usuario inexistente o desactivado responden igual, para no revelar cuál fue.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> credencialesInvalidas() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Credenciales inválidas", null));
    }

    @ExceptionHandler(DemasiadosIntentosException.class)
    public ResponseEntity<ErrorResponse> demasiadosIntentos(DemasiadosIntentosException e) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.getSegundos()))
                .body(new ErrorResponse(e.getMessage(), null));
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorResponse> conflicto(ConflictoException e) {
        Map<String, String> campos = e.getCampo() == null ? null : Map.of(e.getCampo(), e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage(), campos));
    }

    // Una regla de precio del dominio (spec 03-precios-tarifas, 4.2) responde como cualquier otro conflicto.
    @ExceptionHandler(PrecioNoPermitidoException.class)
    public ResponseEntity<ErrorResponse> precioNoPermitido(PrecioNoPermitidoException e) {
        return conflicto(new ConflictoException(e.getMessage(), e.getCampo()));
    }

    @ExceptionHandler(PagoNoPermitidoException.class)
    public ResponseEntity<ErrorResponse> pagoNoPermitido(PagoNoPermitidoException e) {
        return conflicto(new ConflictoException(e.getMessage(), e.getCampo()));
    }

    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(NoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(e.getMessage(), null));
    }
}
