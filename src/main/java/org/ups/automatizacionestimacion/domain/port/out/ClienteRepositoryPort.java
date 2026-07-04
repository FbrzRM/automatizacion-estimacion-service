package org.ups.automatizacionestimacion.domain.port.out;

import org.ups.automatizacionestimacion.domain.model.Cliente;

import java.util.Optional;

public interface ClienteRepositoryPort {

    Optional<Cliente> findById(Long id);
}
