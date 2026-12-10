package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.dto.TurnoDTO;
import ar.edu.centro8.ps.veterinaria.model.Turno;

import java.util.List;
import java.util.Optional;

public interface ITurnoService {
    List<Turno> findAll();
    Optional<Turno> findById(Long id);
    Turno save(TurnoDTO turnoDTO);
    Turno update(Long id, TurnoDTO turnoDTO, String currentUsername, boolean canManageAnyTurno);
    void deleteById(Long id);
}
