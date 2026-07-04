package org.ups.automatizacionestimacion.functional.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.es.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.*;
import org.ups.automatizacionestimacion.functional.ScenarioContext;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class EstimacionSteps {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ScenarioContext scenarioContext;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Cuando("se crea una estimación para el cliente con id {long}")
    public void se_crea_estimacion(long clienteId) {
        Long realId = scenarioContext.getClienteId(clienteId);
        Long idToUse = realId != null ? realId : clienteId;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Long>> request = new HttpEntity<>(Map.of("clienteId", idToUse), headers);

        ResponseEntity<String> response = restTemplate.postForEntity("/estimaciones", request, String.class);
        scenarioContext.setLastResponse(response);
    }

    @Y("la estimación retornada tiene ejecutivaPrecargada igual a verdadero")
    public void estimacion_precargada_verdadero() throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("ejecutivaPrecargada").asBoolean()).isTrue();
    }

    @Y("la estimación retornada tiene ejecutivaPrecargada igual a falso")
    public void estimacion_precargada_falso() throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("ejecutivaPrecargada").asBoolean()).isFalse();
    }

    @Y("la estimación retornada contiene el nombre de ejecutiva {string}")
    public void estimacion_contiene_ejecutiva(String nombre) throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("ejecutivaComercial").asText()).isEqualTo(nombre);
    }

    @Y("la estimación retornada contiene el departamento {string}")
    public void estimacion_contiene_departamento(String departamento) throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("departamento").asText()).isEqualTo(departamento);
    }

    @Y("la estimación retornada contiene la oficina {string}")
    public void estimacion_contiene_oficina(String oficina) throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("oficina").asText()).isEqualTo(oficina);
    }

    @Y("la estimación retornada tiene ejecutivaComercial nula")
    public void estimacion_ejecutiva_nula() throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("ejecutivaComercial").isNull()).isTrue();
    }

    @Y("la estimación retornada tiene departamento nulo")
    public void estimacion_departamento_nulo() throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("departamento").isNull()).isTrue();
    }

    @Y("la estimación retornada tiene oficina nula")
    public void estimacion_oficina_nula() throws Exception {
        JsonNode body = objectMapper.readTree(scenarioContext.getLastResponse().getBody());
        assertThat(body.get("oficina").isNull()).isTrue();
    }
}
