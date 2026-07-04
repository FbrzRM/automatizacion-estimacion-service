package org.ups.automatizacionestimacion.domain.port.in;

import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;

import java.util.Optional;

public interface ObtenerEjecutivaPorClienteUseCase {

    Optional<EjecutivaComercial> obtener(Long clienteId);
}
