package org.ups.automatizacionestimacion.domain.exception;

public class ClienteNotFoundException extends RuntimeException {

    public ClienteNotFoundException(Long clienteId) {
        super("No se encontró el cliente con id " + clienteId);
    }
}
