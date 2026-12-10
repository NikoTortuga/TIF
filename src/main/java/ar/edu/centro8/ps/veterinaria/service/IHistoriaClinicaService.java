package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.dto.HistoriaClinicaDTO;
import ar.edu.centro8.ps.veterinaria.model.HistoriaClinica;

import java.util.List;
import java.util.Optional;

public interface IHistoriaClinicaService {
    List<HistoriaClinica> findAll();
    List<HistoriaClinica> findByMascotaId(Long mascotaId);
    Optional<HistoriaClinica> findById(Long id);
    HistoriaClinica save(HistoriaClinicaDTO dto);
    HistoriaClinica update(Long id, HistoriaClinicaDTO dto);
    void deleteById(Long id);
}
