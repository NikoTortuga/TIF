package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.dto.TurnoDTO;
import ar.edu.centro8.ps.veterinaria.model.EstadoTurno;
import ar.edu.centro8.ps.veterinaria.model.Mascota;
import ar.edu.centro8.ps.veterinaria.model.Turno;
import ar.edu.centro8.ps.veterinaria.model.Veterinario;
import ar.edu.centro8.ps.veterinaria.repository.IMascotaRepository;
import ar.edu.centro8.ps.veterinaria.repository.ITurnoRepository;
import ar.edu.centro8.ps.veterinaria.repository.IVeterinarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TurnoService implements ITurnoService {

    @Autowired
    private ITurnoRepository turnoRepository;

    @Autowired
    private IVeterinarioRepository veterinarioRepository;

    @Autowired
    private IMascotaRepository mascotaRepository;

    @Override
    public List<Turno> findAll() {
        return turnoRepository.findAll();
    }

    @Override
    public Optional<Turno> findById(Long id) {
        return turnoRepository.findById(id);
    }

    @Override
    public Turno save(TurnoDTO turnoDTO) {
        Veterinario veterinario = veterinarioRepository.findById(turnoDTO.veterinarioId())
                .orElseThrow(() -> new RuntimeException("Veterinario no encontrado con id: " + turnoDTO.veterinarioId()));
        Mascota mascota = mascotaRepository.findById(turnoDTO.mascotaId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada con id: " + turnoDTO.mascotaId()));

        Turno turno = new Turno();
        turno.setEstado(turnoDTO.estado() != null ? turnoDTO.estado() : EstadoTurno.PENDIENTE);
        turno.setFechaHora(turnoDTO.fechaHora());
        turno.setMotivoConsulta(turnoDTO.motivoConsulta());
        turno.setVeterinario(veterinario);
        turno.setMascota(mascota);

        return turnoRepository.save(turno);
    }

    @Override
    public Turno update(Long id, TurnoDTO turnoDTO, String currentUsername, boolean canManageAnyTurno) {
        Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado con id: " + id));

        // Regla de negocio: un VETERINARIO solo puede editar sus propios turnos
        if (!canManageAnyTurno) {
            Veterinario vet = turno.getVeterinario();
            boolean esVeterinarioDelTurno = vet != null &&
                    (vet.getMatricula().equalsIgnoreCase(currentUsername)
                            || ("vet." + vet.getNombre()).equalsIgnoreCase(currentUsername));

            if (!esVeterinarioDelTurno) {
                throw new AccessDeniedException("Acceso denegado: El veterinario solo tiene permiso para editar sus propios turnos");
            }
        }

        if (turnoDTO.estado() != null) {
            turno.setEstado(turnoDTO.estado());
        }
        if (turnoDTO.fechaHora() != null) {
            turno.setFechaHora(turnoDTO.fechaHora());
        }
        if (turnoDTO.motivoConsulta() != null && !turnoDTO.motivoConsulta().isBlank()) {
            turno.setMotivoConsulta(turnoDTO.motivoConsulta());
        }
        if (canManageAnyTurno && turnoDTO.veterinarioId() != null) {
            Veterinario veterinario = veterinarioRepository.findById(turnoDTO.veterinarioId())
                    .orElseThrow(() -> new RuntimeException("Veterinario no encontrado con id: " + turnoDTO.veterinarioId()));
            turno.setVeterinario(veterinario);
        }
        if (canManageAnyTurno && turnoDTO.mascotaId() != null) {
            Mascota mascota = mascotaRepository.findById(turnoDTO.mascotaId())
                    .orElseThrow(() -> new RuntimeException("Mascota no encontrada con id: " + turnoDTO.mascotaId()));
            turno.setMascota(mascota);
        }

        return turnoRepository.save(turno);
    }

    @Override
    public void deleteById(Long id) {
        turnoRepository.deleteById(id);
    }
}
