package org.ups.automatizacionestimacion.unit.domain;

import org.junit.jupiter.api.Test;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class EstimacionTest {

    @Test
    void given_clienteConEjecutiva_when_crearParaCliente_then_camposPrecargados() {
        EjecutivaComercial ejecutiva = new EjecutivaComercial("Ana López", "Ventas Sur", "Oficina CDMX");
        Cliente cliente = new Cliente(1L, "Cliente Test", ejecutiva);

        Estimacion estimacion = Estimacion.crearParaCliente(cliente);

        assertThat(estimacion.isEjecutivaPrecargada()).isTrue();
        assertThat(estimacion.getEjecutivaComercial()).isEqualTo("Ana López");
        assertThat(estimacion.getDepartamento()).isEqualTo("Ventas Sur");
        assertThat(estimacion.getOficina()).isEqualTo("Oficina CDMX");
        assertThat(estimacion.getClienteId()).isEqualTo(1L);
        assertThat(estimacion.getFechaCreacion()).isEqualTo(LocalDate.now());
    }

    @Test
    void given_clienteSinEjecutiva_when_crearParaCliente_then_camposNulos() {
        Cliente cliente = new Cliente(2L, "Cliente Sin Ejecutiva", null);

        Estimacion estimacion = Estimacion.crearParaCliente(cliente);

        assertThat(estimacion.isEjecutivaPrecargada()).isFalse();
        assertThat(estimacion.getEjecutivaComercial()).isNull();
        assertThat(estimacion.getDepartamento()).isNull();
        assertThat(estimacion.getOficina()).isNull();
        assertThat(estimacion.getClienteId()).isEqualTo(2L);
    }
}
