package org.ups.automatizacionestimacion.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "estimacion")
@Data
@NoArgsConstructor
public class EstimacionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "ejecutiva_comercial", length = 150)
    private String ejecutivaComercial;

    @Column(length = 100)
    private String departamento;

    @Column(length = 100)
    private String oficina;

    @Column(name = "ejecutiva_precargada", nullable = false)
    private boolean ejecutivaPrecargada;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;
}
