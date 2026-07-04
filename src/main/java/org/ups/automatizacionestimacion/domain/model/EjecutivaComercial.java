package org.ups.automatizacionestimacion.domain.model;

import java.util.Objects;

public final class EjecutivaComercial {

    private final String nombre;
    private final String departamento;
    private final String oficina;

    public EjecutivaComercial(String nombre, String departamento, String oficina) {
        Objects.requireNonNull(nombre, "nombre es obligatorio");
        Objects.requireNonNull(departamento, "departamento es obligatorio");
        Objects.requireNonNull(oficina, "oficina es obligatorio");
        this.nombre       = nombre;
        this.departamento = departamento;
        this.oficina      = oficina;
    }

    public String getNombre()       { return nombre; }
    public String getDepartamento() { return departamento; }
    public String getOficina()      { return oficina; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EjecutivaComercial e)) return false;
        return nombre.equals(e.nombre)
                && departamento.equals(e.departamento)
                && oficina.equals(e.oficina);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre, departamento, oficina);
    }
}
