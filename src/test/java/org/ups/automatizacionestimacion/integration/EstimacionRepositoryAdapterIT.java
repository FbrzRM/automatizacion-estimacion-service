package org.ups.automatizacionestimacion.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.ups.automatizacionestimacion.adapter.out.persistence.EstimacionRepositoryAdapter;
import org.ups.automatizacionestimacion.domain.model.Cliente;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(EstimacionRepositoryAdapter.class)
class EstimacionRepositoryAdapterIT {

    @Autowired
    private EstimacionRepositoryAdapter adapter;

    @Test
    void given_estimacionConPrecarga_when_save_then_persiste() {
        EjecutivaComercial ejecutiva = new EjecutivaComercial("Ana López", "Ventas Sur", "Oficina CDMX");
        Cliente cliente = new Cliente(1L, "Test", ejecutiva);
        Estimacion estimacion = Estimacion.crearParaCliente(cliente);

        Estimacion saved = adapter.save(estimacion);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.isEjecutivaPrecargada()).isTrue();
        assertThat(saved.getEjecutivaComercial()).isEqualTo("Ana López");
    }

    @Test
    void given_estimacionGuardada_when_findById_then_retornaEstimacion() {
        Cliente cliente = new Cliente(2L, "Test Sin Ejecutiva", null);
        Estimacion estimacion = Estimacion.crearParaCliente(cliente);
        Estimacion saved = adapter.save(estimacion);

        Optional<Estimacion> found = adapter.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().isEjecutivaPrecargada()).isFalse();
        assertThat(found.get().getEjecutivaComercial()).isNull();
    }

    @Test
    void given_idInexistente_when_findById_then_retornaEmpty() {
        Optional<Estimacion> result = adapter.findById(99999L);

        assertThat(result).isEmpty();
    }
}
