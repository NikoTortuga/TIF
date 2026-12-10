package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.dto.HistoriaClinicaDTO;
import ar.edu.centro8.ps.veterinaria.model.HistoriaClinica;
import ar.edu.centro8.ps.veterinaria.model.Mascota;
import ar.edu.centro8.ps.veterinaria.repository.IHistoriaClinicaRepository;
import ar.edu.centro8.ps.veterinaria.repository.IMascotaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HistoriaClinicaService implements IHistoriaClinicaService {

    @Autowired
    private IHistoriaClinicaRepository historiaClinicaRepository;

    @Autowired
    private IMascotaRepository mascotaRepository;

    @Override
    public List<HistoriaClinica> findAll() {
        return historiaClinicaRepository.findAll();
    }

    @Override
    public List<HistoriaClinica> findByMascotaId(Long mascotaId) {
        return historiaClinicaRepository.findByMascotaId(mascotaId);
    }

    @Override
    public Optional<HistoriaClinica> findById(Long id) {
        return historiaClinicaRepository.findById(id);
    }

    @Override
    public HistoriaClinica save(HistoriaClinicaDTO dto) {
        Mascota mascota = mascotaRepository.findById(dto.mascotaId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada con id: " + dto.mascotaId()));

        HistoriaClinica hc = new HistoriaClinica();
        hc.setAlergias(dto.alergias());
        hc.setPeso(dto.peso());
        hc.setVacunas(dto.vacunas());
        hc.setObservaciones(dto.observaciones());
        hc.setMascota(mascota);

        return historiaClinicaRepository.save(hc);
    }

    @Override
    public HistoriaClinica update(Long id, HistoriaClinicaDTO dto) {
        return historiaClinicaRepository.findById(id).map(existing -> {
            if (dto.alergias() != null) existing.setAlergias(dto.alergias());
            if (dto.peso() != null) existing.setPeso(dto.peso());
            if (dto.vacunas() != null) existing.setVacunas(dto.vacunas());
            if (dto.observaciones() != null) existing.setObservaciones(dto.observaciones());
            if (dto.mascotaId() != null) {
                Mascota mascota = mascotaRepository.findById(dto.mascotaId())
                        .orElseThrow(() -> new RuntimeException("Mascota no encontrada con id: " + dto.mascotaId()));
                existing.setMascota(mascota);
            }
            return historiaClinicaRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Historia clinica no encontrada con id: " + id));
    }

    @Override
    public void deleteById(Long id) {
        historiaClinicaRepository.deleteById(id);
    }
}
