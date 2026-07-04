package org.ups.automatizacionestimacion.unit.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.automatizacionestimacion.application.usecase.CrearEstimacionUseCaseImpl;
import org.ups.automatizacionestimacion.domain.exception.ClienteNotFoundException;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;
import org.ups.automatizacionestimacion.domain.port.in.CrearEstimacionUseCase;
import org.ups.automatizacionestimacion.domain.port.out.ClienteRepositoryPort;
import org.ups.automatizacionestimacion.domain.port.out.EstimacionRepositoryPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrearEstimacionUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepositoryPort;

    @Mock
    private EstimacionRepositoryPort estimacionRepositoryPort;

    private CrearEstimacionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CrearEstimacionUseCaseImpl(clienteRepositoryPort, estimacionRepositoryPort);
    }

    @Test
    void given_clienteConEjecutiva_when_crear_then_estimacionPrecargada() {
        EjecutivaComercial ejecutiva = new EjecutivaComercial("María García", "Ventas Norte", "Oficina Monterrey");
        Cliente cliente = new Cliente(1L, "Empresa ABC", ejecutiva);
        when(clienteRepositoryPort.findById(1L)).thenReturn(Optional.of(cliente));
        when(estimacionRepositoryPort.save(any())).thenAnswer(inv -> {
            Estimacion e = inv.getArgument(0);
            e.setId(100L);
            return e;
        });

        Estimacion result = useCase.crear(1L);

        assertThat(result.isEjecutivaPrecargada()).isTrue();
        assertThat(result.getEjecutivaComercial()).isEqualTo("María García");
        assertThat(result.getDepartamento()).isEqualTo("Ventas Norte");
        assertThat(result.getOficina()).isEqualTo("Oficina Monterrey");
        assertThat(result.getClienteId()).isEqualTo(1L);
    }

    @Test
    void given_clienteSinEjecutiva_when_crear_then_estimacionSinPrecargar() {
        Cliente cliente = new Cliente(2L, "Empresa XYZ", null);
        when(clienteRepositoryPort.findById(2L)).thenReturn(Optional.of(cliente));
        when(estimacionRepositoryPort.save(any())).thenAnswer(inv -> {
            Estimacion e = inv.getArgument(0);
            e.setId(101L);
            return e;
        });

        Estimacion result = useCase.crear(2L);

        assertThat(result.isEjecutivaPrecargada()).isFalse();
        assertThat(result.getEjecutivaComercial()).isNull();
        assertThat(result.getDepartamento()).isNull();
        assertThat(result.getOficina()).isNull();
    }

    @Test
    void given_clienteNoExiste_when_crear_then_lanzaException() {
        when(clienteRepositoryPort.findById(9999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.crear(9999L))
                .isInstanceOf(ClienteNotFoundException.class)
                .hasMessageContaining("9999");
    }
}
