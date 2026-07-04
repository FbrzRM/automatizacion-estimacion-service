package org.ups.automatizacionestimacion.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.ClienteJpaEntity;

public interface ClienteJpaRepository extends JpaRepository<ClienteJpaEntity, Long> {
}
