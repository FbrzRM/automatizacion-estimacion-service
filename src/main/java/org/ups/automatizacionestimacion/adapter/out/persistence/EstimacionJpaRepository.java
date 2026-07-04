package org.ups.automatizacionestimacion.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.EstimacionJpaEntity;

public interface EstimacionJpaRepository extends JpaRepository<EstimacionJpaEntity, Long> {
}
