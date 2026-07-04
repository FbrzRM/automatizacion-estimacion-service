package org.ups.automatizacionestimacion.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.ups.automatizacionestimacion.adapter.out.persistence.ClienteRepositoryAdapter;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.ClienteJpaEntity;
import org.ups.automatizacionestimacion.adapter.out.persistence.entity.EjecutivaComercialJpaEntity;
import org.ups.automatizacionestimacion.adapter.out.persistence.ClienteJpaRepository;
import org.ups.automatizacionestimacion.domain.model.Cliente;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(ClienteRepositoryAdapter.class)
class ClienteRepositoryAdapterIT {

    @Autowired
    private ClienteRepositoryAdapter adapter;

    @Autowired
    private ClienteJpaRepository clienteJpaRepository;

    @Test
    void given_clienteConEjecutiva_when_findById_then_retornaClienteConEjecutiva() {
        EjecutivaComercialJpaEntity ejecutiva = new EjecutivaComercialJpaEntity();
        ejecutiva.setNombre("María García");
        ejecutiva.setDepartamento("Ventas Norte");
        ejecutiva.setOficina("Oficina Monterrey");

        ClienteJpaEntity clienteEntity = new ClienteJpaEntity();
        clienteEntity.setNombre("Empresa ABC");
        clienteEntity.setEjecutivaAsignada(ejecutiva);
        ClienteJpaEntity saved = clienteJpaRepository.save(clienteEntity);

        Optional<Cliente> result = adapter.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().tieneEjecutivaAsignada()).isTrue();
        assertThat(result.get().getEjecutivaAsignada().getNombre()).isEqualTo("María García");
        assertThat(result.get().getEjecutivaAsignada().getDepartamento()).isEqualTo("Ventas Norte");
    }

    @Test
    void given_clienteSinEjecutiva_when_findById_then_retornaClienteSinEjecutiva() {
        ClienteJpaEntity clienteEntity = new ClienteJpaEntity();
        clienteEntity.setNombre("Empresa XYZ");
        clienteEntity.setEjecutivaAsignada(null);
        ClienteJpaEntity saved = clienteJpaRepository.save(clienteEntity);

        Optional<Cliente> result = adapter.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().tieneEjecutivaAsignada()).isFalse();
        assertThat(result.get().getEjecutivaAsignada()).isNull();
    }

    @Test
    void given_idInexistente_when_findById_then_retornaEmpty() {
        Optional<Cliente> result = adapter.findById(99999L);

        assertThat(result).isEmpty();
    }
}
