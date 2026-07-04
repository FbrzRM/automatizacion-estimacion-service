package org.ups.automatizacionestimacion.functional.steps;

import io.cucumber.java.es.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.ups.automatizacionestimacion.adapter.out.persistence.ClienteJpaRepository;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.ClienteJpaEntity;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.EjecutivaComercialJpaEntity;
import org.ups.automatizacionestimacion.functional.ScenarioContext;

import static org.assertj.core.api.Assertions.assertThat;

public class ClienteSteps {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ClienteJpaRepository clienteJpaRepository;

    @Autowired
    private ScenarioContext scenarioContext;

    @Dado("que existe una ejecutiva con nombre {string}, departamento {string} y oficina {string}")
    public void que_existe_ejecutiva(String nombre, String departamento, String oficina) {
        EjecutivaComercialJpaEntity ejecutivaEntity = new EjecutivaComercialJpaEntity();
        ejecutivaEntity.setNombre(nombre);
        ejecutivaEntity.setDepartamento(departamento);
        ejecutivaEntity.setOficina(oficina);
        scenarioContext.setEjecutivaEntity(ejecutivaEntity);
    }

    @Y("que existe un cliente con id {long} y nombre {string} con la ejecutiva asignada")
    public void que_existe_cliente_con_ejecutiva(long id, String nombre) {
        ClienteJpaEntity clienteEntity = new ClienteJpaEntity();
        clienteEntity.setNombre(nombre);
        clienteEntity.setEjecutivaAsignada(scenarioContext.getEjecutivaEntity());
        ClienteJpaEntity saved = clienteJpaRepository.save(clienteEntity);
        scenarioContext.putClienteId(id, saved.getId());
    }

    @Y("que existe un cliente con id {long} y nombre {string} sin ejecutiva asignada")
    public void que_existe_cliente_sin_ejecutiva(long id, String nombre) {
        ClienteJpaEntity clienteEntity = new ClienteJpaEntity();
        clienteEntity.setNombre(nombre);
        clienteEntity.setEjecutivaAsignada(null);
        ClienteJpaEntity saved = clienteJpaRepository.save(clienteEntity);
        scenarioContext.putClienteId(id, saved.getId());
    }

    @Cuando("se consultan los datos de ejecutiva del cliente con id {long}")
    public void se_consultan_datos_ejecutiva(long clienteId) {
        Long realId = scenarioContext.getClienteId(clienteId);
        String url = realId != null
                ? "/clientes/" + realId + "/ejecutiva"
                : "/clientes/" + clienteId + "/ejecutiva";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        scenarioContext.setLastResponse(response);
    }

    @Entonces("la respuesta tiene código HTTP {int}")
    public void la_respuesta_tiene_codigo(int expectedStatus) {
        assertThat(scenarioContext.getLastResponse().getStatusCode().value()).isEqualTo(expectedStatus);
    }

    @Y("la respuesta contiene el nombre de ejecutiva {string}")
    public void la_respuesta_contiene_nombre(String nombre) {
        assertThat(scenarioContext.getLastResponse().getBody()).contains(nombre);
    }

    @Y("la respuesta contiene el departamento {string}")
    public void la_respuesta_contiene_departamento(String departamento) {
        assertThat(scenarioContext.getLastResponse().getBody()).contains(departamento);
    }

    @Y("la respuesta contiene la oficina {string}")
    public void la_respuesta_contiene_oficina(String oficina) {
        assertThat(scenarioContext.getLastResponse().getBody()).contains(oficina);
    }
}
