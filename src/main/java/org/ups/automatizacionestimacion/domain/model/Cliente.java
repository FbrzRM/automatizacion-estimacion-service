package org.ups.automatizacionestimacion.domain.model;

public final class Cliente {

    private final Long id;
    private final String nombre;
    private final EjecutivaComercial ejecutivaAsignada;

    public Cliente(Long id, String nombre, EjecutivaComercial ejecutivaAsignada) {
        this.id                = id;
        this.nombre            = nombre;
        this.ejecutivaAsignada = ejecutivaAsignada;
    }

    public Long getId()                           { return id; }
    public String getNombre()                     { return nombre; }
    public EjecutivaComercial getEjecutivaAsignada() { return ejecutivaAsignada; }

    public boolean tieneEjecutivaAsignada() {
        return ejecutivaAsignada != null;
    }
}
