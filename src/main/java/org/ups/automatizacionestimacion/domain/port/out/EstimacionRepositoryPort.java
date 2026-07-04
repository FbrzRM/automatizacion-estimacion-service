package org.ups.automatizacionestimacion.domain.port.out;

import org.ups.automatizacionestimacion.domain.model.Estimacion;

import java.util.Optional;

public interface EstimacionRepositoryPort {

    Estimacion save(Estimacion estimacion);

    Optional<Estimacion> findById(Long id);
}
