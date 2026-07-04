package org.ups.automatizacionestimacion.adapter.out.persistence;

import org.springframework.stereotype.Repository;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.ClienteJpaEntity;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.EjecutivaComercialJpaEntity;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;
import org.ups.automatizacionestimacion.domain.port.out.ClienteRepositoryPort;

import java.util.Optional;

@Repository
public class ClienteRepositoryAdapter implements ClienteRepositoryPort {

    private final ClienteJpaRepository repository;

    public ClienteRepositoryAdapter(ClienteJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Cliente> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    private Cliente toDomain(ClienteJpaEntity entity) {
        EjecutivaComercial ejecutiva = null;
        if (entity.getEjecutivaAsignada() != null) {
            EjecutivaComercialJpaEntity ej = entity.getEjecutivaAsignada();
            ejecutiva = new EjecutivaComercial(ej.getNombre(), ej.getDepartamento(), ej.getOficina());
        }
        return new Cliente(entity.getId(), entity.getNombre(), ejecutiva);
    }
}
