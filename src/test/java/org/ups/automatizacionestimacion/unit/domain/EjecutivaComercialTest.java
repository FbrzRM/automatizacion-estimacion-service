package org.ups.automatizacionestimacion.unit.domain;

import org.junit.jupiter.api.Test;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class EjecutivaComercialTest {

    private final EjecutivaComercial ejecutiva =
            new EjecutivaComercial("Ana López", "Ventas Norte", "Oficina CDMX");

    @Test
    void constructor_rejects_null_nombre() {
        assertThatNullPointerException().isThrownBy(
                () -> new EjecutivaComercial(null, "Dep", "Of"));
    }

    @Test
    void constructor_rejects_null_departamento() {
        assertThatNullPointerException().isThrownBy(
                () -> new EjecutivaComercial("Ana", null, "Of"));
    }

    @Test
    void constructor_rejects_null_oficina() {
        assertThatNullPointerException().isThrownBy(
                () -> new EjecutivaComercial("Ana", "Dep", null));
    }

    @Test
    void equals_same_reference_returns_true() {
        assertThat(ejecutiva).isEqualTo(ejecutiva);
    }

    @Test
    void equals_null_returns_false() {
        assertThat(ejecutiva).isNotEqualTo(null);
    }

    @Test
    void equals_different_type_returns_false() {
        assertThat(ejecutiva).isNotEqualTo("not an EjecutivaComercial");
    }

    @Test
    void equals_equal_object_returns_true() {
        EjecutivaComercial other = new EjecutivaComercial("Ana López", "Ventas Norte", "Oficina CDMX");
        assertThat(ejecutiva).isEqualTo(other);
    }

    @Test
    void equals_different_nombre_returns_false() {
        EjecutivaComercial other = new EjecutivaComercial("María", "Ventas Norte", "Oficina CDMX");
        assertThat(ejecutiva).isNotEqualTo(other);
    }

    @Test
    void hashCode_equal_objects_have_same_hash() {
        EjecutivaComercial other = new EjecutivaComercial("Ana López", "Ventas Norte", "Oficina CDMX");
        assertThat(ejecutiva.hashCode()).isEqualTo(other.hashCode());
    }
}
