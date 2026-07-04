package org.ups.automatizacionestimacion.unit.usecase;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.ups.automatizacionestimacion.adapter.in.web.EstimacionController;
import org.ups.automatizacionestimacion.adapter.in.web.mapper.EstimacionWebMapper;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;
import org.ups.automatizacionestimacion.domain.port.in.CrearEstimacionUseCase;
import org.ups.automatizacionestimacion.domain.port.out.EstimacionRepositoryPort;
import org.ups.automatizacionestimacion.openapi.generated.model.CrearEstimacionRequest;
import org.ups.automatizacionestimacion.openapi.generated.model.EstimacionDto;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EstimacionControllerTest {

    private final CrearEstimacionUseCase crearUseCase = mock(CrearEstimacionUseCase.class);
    private final EstimacionRepositoryPort repositoryPort = mock(EstimacionRepositoryPort.class);
    private final EstimacionWebMapper mapper = new EstimacionWebMapper();
    private final EstimacionController controller =
            new EstimacionController(crearUseCase, repositoryPort, mapper);

    @Test
    void getEstimacion_found_returns_200() {
        EjecutivaComercial ej = new EjecutivaComercial("Ana", "Ventas", "CDMX");
        Cliente cliente = new Cliente(1L, "Test", ej);
        Estimacion estimacion = Estimacion.crearParaCliente(cliente);
        estimacion.setId(42L);

        when(repositoryPort.findById(42L)).thenReturn(Optional.of(estimacion));

        ResponseEntity<EstimacionDto> response = controller.getEstimacion(42L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getEjecutivaComercial()).isEqualTo("Ana");
    }

    @Test
    void getEstimacion_not_found_returns_404() {
        when(repositoryPort.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<EstimacionDto> response = controller.getEstimacion(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void crearEstimacion_returns_201_with_location() {
        EjecutivaComercial ej = new EjecutivaComercial("María", "Ventas Sur", "Monterrey");
        Cliente cliente = new Cliente(5L, "Empresa", ej);
        Estimacion estimacion = Estimacion.crearParaCliente(cliente);
        estimacion.setId(10L);

        CrearEstimacionRequest request = new CrearEstimacionRequest();
        request.setClienteId(5L);
        when(crearUseCase.crear(5L)).thenReturn(estimacion);

        ResponseEntity<EstimacionDto> response = controller.crearEstimacion(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getEjecutivaPrecargada()).isTrue();
    }
}
