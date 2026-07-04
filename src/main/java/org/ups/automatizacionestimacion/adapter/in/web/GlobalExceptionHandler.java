package org.ups.automatizacionestimacion.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.ups.automatizacionestimacion.domain.exception.ClienteNotFoundException;
import org.ups.automatizacionestimacion.openapi.generated.model.ErrorDto;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ClienteNotFoundException.class)
    public ResponseEntity<ErrorDto> handleClienteNotFound(ClienteNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(errorDto("CLIENTE_NO_ENCONTRADO", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorDto("ERROR_INTERNO", "Ocurrió un error interno del servidor"));
    }

    private ErrorDto errorDto(String codigo, String mensaje) {
        ErrorDto dto = new ErrorDto();
        dto.setCodigo(codigo);
        dto.setMensaje(mensaje);
        dto.setTimestamp(OffsetDateTime.now());
        return dto;
    }
}
