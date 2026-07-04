package org.ups.automatizacionestimacion.application.usecase;

import org.springframework.stereotype.Service;
import org.ups.automatizacionestimacion.domain.exception.ClienteNotFoundException;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.port.in.CrearEstimacionUseCase;
import org.ups.automatizacionestimacion.domain.port.out.ClienteRepositoryPort;
import org.ups.automatizacionestimacion.domain.port.out.EstimacionRepositoryPort;

@Service
public class CrearEstimacionUseCaseImpl implements CrearEstimacionUseCase {

    private final ClienteRepositoryPort clienteRepositoryPort;
    private final EstimacionRepositoryPort estimacionRepositoryPort;

    public CrearEstimacionUseCaseImpl(ClienteRepositoryPort clienteRepositoryPort,
                                      EstimacionRepositoryPort estimacionRepositoryPort) {
        this.clienteRepositoryPort    = clienteRepositoryPort;
        this.estimacionRepositoryPort = estimacionRepositoryPort;
    }

    @Override
    public Estimacion crear(Long clienteId) {
        Cliente cliente = clienteRepositoryPort.findById(clienteId)
                .orElseThrow(() -> new ClienteNotFoundException(clienteId));
        Estimacion estimacion = Estimacion.crearParaCliente(cliente);
        return estimacionRepositoryPort.save(estimacion);
    }
}
