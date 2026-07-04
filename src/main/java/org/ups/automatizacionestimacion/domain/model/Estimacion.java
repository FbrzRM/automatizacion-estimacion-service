package org.ups.automatizacionestimacion.domain.model;

import java.time.LocalDate;

public final class Estimacion {

    private Long id;
    private final Long clienteId;
    private final String ejecutivaComercial;
    private final String departamento;
    private final String oficina;
    private final boolean ejecutivaPrecargada;
    private final LocalDate fechaCreacion;

    private Estimacion(Builder builder) {
        this.id                 = builder.id;
        this.clienteId          = builder.clienteId;
        this.ejecutivaComercial = builder.ejecutivaComercial;
        this.departamento       = builder.departamento;
        this.oficina            = builder.oficina;
        this.ejecutivaPrecargada = builder.ejecutivaPrecargada;
        this.fechaCreacion      = builder.fechaCreacion;
    }

    public static Estimacion crearParaCliente(Cliente cliente) {
        Builder builder = new Builder()
                .clienteId(cliente.getId())
                .fechaCreacion(LocalDate.now());

        if (cliente.tieneEjecutivaAsignada()) {
            EjecutivaComercial ej = cliente.getEjecutivaAsignada();
            builder.ejecutivaComercial(ej.getNombre())
                   .departamento(ej.getDepartamento())
                   .oficina(ej.getOficina())
                   .ejecutivaPrecargada(true);
        } else {
            builder.ejecutivaPrecargada(false);
        }

        return builder.build();
    }

    public void setId(Long id) { this.id = id; }

    public Long getId()                  { return id; }
    public Long getClienteId()           { return clienteId; }
    public String getEjecutivaComercial(){ return ejecutivaComercial; }
    public String getDepartamento()      { return departamento; }
    public String getOficina()           { return oficina; }
    public boolean isEjecutivaPrecargada(){ return ejecutivaPrecargada; }
    public LocalDate getFechaCreacion()  { return fechaCreacion; }

    public static class Builder {
        private Long id;
        private Long clienteId;
        private String ejecutivaComercial;
        private String departamento;
        private String oficina;
        private boolean ejecutivaPrecargada;
        private LocalDate fechaCreacion;

        public Builder id(Long id)                          { this.id = id; return this; }
        public Builder clienteId(Long v)                    { this.clienteId = v; return this; }
        public Builder ejecutivaComercial(String v)         { this.ejecutivaComercial = v; return this; }
        public Builder departamento(String v)               { this.departamento = v; return this; }
        public Builder oficina(String v)                    { this.oficina = v; return this; }
        public Builder ejecutivaPrecargada(boolean v)       { this.ejecutivaPrecargada = v; return this; }
        public Builder fechaCreacion(LocalDate v)           { this.fechaCreacion = v; return this; }
        public Estimacion build()                           { return new Estimacion(this); }
    }
}
