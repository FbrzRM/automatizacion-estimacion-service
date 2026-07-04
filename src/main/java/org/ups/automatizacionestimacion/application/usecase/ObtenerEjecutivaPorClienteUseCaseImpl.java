package org.ups.automatizacionestimacion.application.usecase;

import org.springframework.stereotype.Service;
import org.ups.automatizacionestimacion.domain.exception.ClienteNotFoundException;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;
import org.ups.automatizacionestimacion.domain.port.in.ObtenerEjecutivaPorClienteUseCase;
import org.ups.automatizacionestimacion.domain.port.out.ClienteRepositoryPort;

import java.util.Optional;

@Service
public class ObtenerEjecutivaPorClienteUseCaseImpl implements ObtenerEjecutivaPorClienteUseCase {

    private final ClienteRepositoryPort clienteRepositoryPort;

    public ObtenerEjecutivaPorClienteUseCaseImpl(ClienteRepositoryPort clienteRepositoryPort) {
        this.clienteRepositoryPort = clienteRepositoryPort;
    }

    @Override
    public Optional<EjecutivaComercial> obtener(Long clienteId) {
        Cliente cliente = clienteRepositoryPort.findById(clienteId)
                .orElseThrow(() -> new ClienteNotFoundException(clienteId));
        return Optional.ofNullable(cliente.getEjecutivaAsignada());
    }
}
