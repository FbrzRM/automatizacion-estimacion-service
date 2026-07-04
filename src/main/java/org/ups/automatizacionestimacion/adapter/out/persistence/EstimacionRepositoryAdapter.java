package org.ups.automatizacionestimacion.adapter.out.persistence;

import org.springframework.stereotype.Repository;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.EstimacionJpaEntity;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.port.out.EstimacionRepositoryPort;

import java.util.Optional;

@Repository
public class EstimacionRepositoryAdapter implements EstimacionRepositoryPort {

    private final EstimacionJpaRepository repository;

    public EstimacionRepositoryAdapter(EstimacionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Estimacion save(Estimacion estimacion) {
        EstimacionJpaEntity entity = toEntity(estimacion);
        EstimacionJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Estimacion> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    private EstimacionJpaEntity toEntity(Estimacion estimacion) {
        EstimacionJpaEntity entity = new EstimacionJpaEntity();
        entity.setClienteId(estimacion.getClienteId());
        entity.setEjecutivaComercial(estimacion.getEjecutivaComercial());
        entity.setDepartamento(estimacion.getDepartamento());
        entity.setOficina(estimacion.getOficina());
        entity.setEjecutivaPrecargada(estimacion.isEjecutivaPrecargada());
        entity.setFechaCreacion(estimacion.getFechaCreacion());
        return entity;
    }

    private Estimacion toDomain(EstimacionJpaEntity entity) {
        return new Estimacion.Builder()
                .id(entity.getId())
                .clienteId(entity.getClienteId())
                .ejecutivaComercial(entity.getEjecutivaComercial())
                .departamento(entity.getDepartamento())
                .oficina(entity.getOficina())
                .ejecutivaPrecargada(entity.isEjecutivaPrecargada())
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }
}
