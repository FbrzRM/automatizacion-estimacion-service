package org.ups.automatizacionestimacion.functional;

import io.cucumber.spring.ScenarioScope;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.EjecutivaComercialJpaEntity;

import java.util.HashMap;
import java.util.Map;

@Component
@ScenarioScope
public class ScenarioContext {

    private ResponseEntity<String> lastResponse;
    private EjecutivaComercialJpaEntity ejecutivaEntity;
    private final Map<Long, Long> clienteIdMapping = new HashMap<>();

    public ResponseEntity<String> getLastResponse()    { return lastResponse; }
    public void setLastResponse(ResponseEntity<String> r) { this.lastResponse = r; }

    public EjecutivaComercialJpaEntity getEjecutivaEntity()    { return ejecutivaEntity; }
    public void setEjecutivaEntity(EjecutivaComercialJpaEntity e) { this.ejecutivaEntity = e; }

    public void putClienteId(long scenarioId, Long realId) { clienteIdMapping.put(scenarioId, realId); }
    public Long getClienteId(long scenarioId)              { return clienteIdMapping.get(scenarioId); }
}
