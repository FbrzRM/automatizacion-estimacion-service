package org.ups.automatizacionestimacion.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.ups.automatizacionestimacion.adapter.in.web.mapper.EstimacionWebMapper;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;
import org.ups.automatizacionestimacion.domain.port.in.ObtenerEjecutivaPorClienteUseCase;
import org.ups.automatizacionestimacion.openapi.generated.api.ClientesApi;
import org.ups.automatizacionestimacion.openapi.generated.model.EjecutivaComercialDto;

import java.util.Optional;

@RestController
public class ClienteController implements ClientesApi {

    private final ObtenerEjecutivaPorClienteUseCase useCase;
    private final EstimacionWebMapper mapper;

    public ClienteController(ObtenerEjecutivaPorClienteUseCase useCase,
                              EstimacionWebMapper mapper) {
        this.useCase = useCase;
        this.mapper  = mapper;
    }

    @Override
    public ResponseEntity<EjecutivaComercialDto> getEjecutivaPorCliente(Long clienteId) {
        Optional<EjecutivaComercial> ejecutiva = useCase.obtener(clienteId);
        return ejecutiva
                .map(e -> ResponseEntity.ok(mapper.toDto(e)))
                .orElse(ResponseEntity.noContent().build());
    }
}
