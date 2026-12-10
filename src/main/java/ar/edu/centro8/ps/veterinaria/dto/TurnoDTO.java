package ar.edu.centro8.ps.veterinaria.dto;

import ar.edu.centro8.ps.veterinaria.model.EstadoTurno;

import java.time.LocalDateTime;

public record TurnoDTO(
        Long id,
        EstadoTurno estado,
        LocalDateTime fechaHora,
        String motivoConsulta,
        Long veterinarioId,
        Long mascotaId
) {
}
