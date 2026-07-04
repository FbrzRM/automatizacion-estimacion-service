package org.ups.automatizacionestimacion.domain.port.in;

import org.ups.automatizacionestimacion.domain.model.Estimacion;

public interface CrearEstimacionUseCase {

    Estimacion crear(Long clienteId);
}
