package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.model.Mascota;

import java.util.List;
import java.util.Optional;

public interface IMascotaService {
    List<Mascota> findAll();
    Optional<Mascota> findById(Long id);
    Mascota save(Mascota mascota);
    Mascota update(Long id, Mascota mascota);
    void deleteById(Long id);
}
