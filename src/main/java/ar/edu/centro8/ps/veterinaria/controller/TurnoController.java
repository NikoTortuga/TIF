package ar.edu.centro8.ps.veterinaria.controller;

import ar.edu.centro8.ps.veterinaria.dto.TurnoDTO;
import ar.edu.centro8.ps.veterinaria.model.Turno;
import ar.edu.centro8.ps.veterinaria.service.ITurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {

    @Autowired
    private ITurnoService turnoService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO', 'RECEPCIONISTA', 'CLIENTE') and hasAuthority('READ')")
    public ResponseEntity<List<Turno>> getAllTurnos() {
        return ResponseEntity.ok(turnoService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO', 'RECEPCIONISTA', 'CLIENTE') and hasAuthority('READ')")
    public ResponseEntity<Turno> getTurnoById(@PathVariable Long id) {
        return turnoService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'RECEPCIONISTA') and hasAuthority('CREATE')")
    public ResponseEntity<Turno> createTurno(@RequestBody TurnoDTO turnoDTO) {
        return new ResponseEntity<>(turnoService.save(turnoDTO), HttpStatus.CREATED);
    }

    /**
     * Administradores y recepcionistas pueden editar cualquier turno.
     * Los veterinarios solo tienen permiso para editar los turnos asignados a ellos.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'RECEPCIONISTA', 'VETERINARIO') and hasAuthority('UPDATE')")
    public ResponseEntity<Turno> updateTurno(@PathVariable Long id,
                                             @RequestBody TurnoDTO turnoDTO,
                                             Authentication authentication) {
        boolean canManageAnyTurno = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR")
                        || a.getAuthority().equals("ROLE_RECEPCIONISTA"));
        String username = authentication.getName();

        return ResponseEntity.ok(turnoService.update(id, turnoDTO, username, canManageAnyTurno));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('DELETE')")
    public ResponseEntity<Void> deleteTurno(@PathVariable Long id) {
        turnoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
