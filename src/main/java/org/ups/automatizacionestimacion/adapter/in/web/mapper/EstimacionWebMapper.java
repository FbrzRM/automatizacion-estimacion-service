package org.ups.automatizacionestimacion.adapter.in.web.mapper;

import org.springframework.stereotype.Component;
import org.ups.automatizacionestimacion.domain.model.Estimacion;
import org.ups.automatizacionestimacion.domain.model.EjecutivaComercial;
import org.ups.automatizacionestimacion.openapi.generated.model.EjecutivaComercialDto;
import org.ups.automatizacionestimacion.openapi.generated.model.EstimacionDto;

import java.time.LocalDate;

@Component
public class EstimacionWebMapper {

    public EjecutivaComercialDto toDto(EjecutivaComercial domain) {
        EjecutivaComercialDto dto = new EjecutivaComercialDto();
        dto.setNombre(domain.getNombre());
        dto.setDepartamento(domain.getDepartamento());
        dto.setOficina(domain.getOficina());
        return dto;
    }

    public EstimacionDto toDto(Estimacion domain) {
        EstimacionDto dto = new EstimacionDto();
        dto.setId(domain.getId());
        dto.setClienteId(domain.getClienteId());
        dto.setEjecutivaComercial(domain.getEjecutivaComercial());
        dto.setDepartamento(domain.getDepartamento());
        dto.setOficina(domain.getOficina());
        dto.setEjecutivaPrecargada(domain.isEjecutivaPrecargada());
        dto.setFechaCreacion(domain.getFechaCreacion() != null
                ? domain.getFechaCreacion()
                : LocalDate.now());
        return dto;
    }
}
