package ar.edu.centro8.ps.veterinaria.dto;

public record HistoriaClinicaDTO(
        Long id,
        String alergias,
        Double peso,
        String vacunas,
        String observaciones,
        Long mascotaId
) {
}
