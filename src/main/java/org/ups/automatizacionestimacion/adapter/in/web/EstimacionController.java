package org.ups.automatizacionestimacion.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.ups.automatizacionestimacion.adapter.in.web.mapper.EstimacionWebMapper;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.port.in.CrearEstimacionUseCase;
import org.ups.automatizacionestimacion.domain.port.out.EstimacionRepositoryPort;
import org.ups.automatizacionestimacion.openapi.generated.api.EstimacionesApi;
import org.ups.automatizacionestimacion.openapi.generated.model.CrearEstimacionRequest;
import org.ups.automatizacionestimacion.openapi.generated.model.EstimacionDto;

import java.net.URI;

@RestController
public class EstimacionController implements EstimacionesApi {

    private final CrearEstimacionUseCase crearUseCase;
    private final EstimacionRepositoryPort estimacionRepositoryPort;
    private final EstimacionWebMapper mapper;

    public EstimacionController(CrearEstimacionUseCase crearUseCase,
                                EstimacionRepositoryPort estimacionRepositoryPort,
                                EstimacionWebMapper mapper) {
        this.crearUseCase             = crearUseCase;
        this.estimacionRepositoryPort = estimacionRepositoryPort;
        this.mapper                   = mapper;
    }

    @Override
    public ResponseEntity<EstimacionDto> crearEstimacion(CrearEstimacionRequest crearEstimacionRequest) {
        Estimacion estimacion = crearUseCase.crear(crearEstimacionRequest.getClienteId());
        EstimacionDto dto = mapper.toDto(estimacion);
        return ResponseEntity
                .created(URI.create("/api/v1/estimaciones/" + dto.getId()))
                .body(dto);
    }

    @Override
    public ResponseEntity<EstimacionDto> getEstimacion(Long estimacionId) {
        return estimacionRepositoryPort.findById(estimacionId)
                .map(e -> ResponseEntity.ok(mapper.toDto(e)))
                .orElse(ResponseEntity.notFound().build());
    }
}
