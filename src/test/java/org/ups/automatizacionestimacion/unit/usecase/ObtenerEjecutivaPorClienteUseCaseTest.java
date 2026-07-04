package org.ups.automatizacionestimacion.unit.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.automatizacionestimacion.application.usecase.ObtenerEjecutivaPorClienteUseCaseImpl;
import org.ups.automatizacionestimacion.domain.exception.ClienteNotFoundException;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;
import org.ups.automatizacionestimacion.domain.port.in.ObtenerEjecutivaPorClienteUseCase;
import org.ups.automatizacionestimacion.domain.port.out.ClienteRepositoryPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObtenerEjecutivaPorClienteUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepositoryPort;

    private ObtenerEjecutivaPorClienteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ObtenerEjecutivaPorClienteUseCaseImpl(clienteRepositoryPort);
    }

    @Test
    void given_clienteConEjecutiva_when_obtener_then_retornaEjecutiva() {
        EjecutivaComercial ejecutiva = new EjecutivaComercial("María García", "Ventas Norte", "Oficina Monterrey");
        Cliente cliente = new Cliente(1L, "Empresa ABC", ejecutiva);
        when(clienteRepositoryPort.findById(1L)).thenReturn(Optional.of(cliente));

        Optional<EjecutivaComercial> result = useCase.obtener(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getNombre()).isEqualTo("María García");
        assertThat(result.get().getDepartamento()).isEqualTo("Ventas Norte");
        assertThat(result.get().getOficina()).isEqualTo("Oficina Monterrey");
    }

    @Test
    void given_clienteSinEjecutiva_when_obtener_then_retornaEmpty() {
        Cliente cliente = new Cliente(2L, "Empresa XYZ", null);
        when(clienteRepositoryPort.findById(2L)).thenReturn(Optional.of(cliente));

        Optional<EjecutivaComercial> result = useCase.obtener(2L);

        assertThat(result).isEmpty();
    }

    @Test
    void given_clienteNoExiste_when_obtener_then_lanzaException() {
        when(clienteRepositoryPort.findById(9999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.obtener(9999L))
                .isInstanceOf(ClienteNotFoundException.class)
                .hasMessageContaining("9999");
    }
}
