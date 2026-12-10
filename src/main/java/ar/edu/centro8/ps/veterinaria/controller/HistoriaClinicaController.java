package ar.edu.centro8.ps.veterinaria.controller;

import ar.edu.centro8.ps.veterinaria.dto.HistoriaClinicaDTO;
import ar.edu.centro8.ps.veterinaria.model.HistoriaClinica;
import ar.edu.centro8.ps.veterinaria.service.IHistoriaClinicaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historias-clinicas")
public class HistoriaClinicaController {

    @Autowired
    private IHistoriaClinicaService historiaClinicaService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO') and hasAuthority('READ')")
    public ResponseEntity<List<HistoriaClinica>> getAllHistoriasClinicas() {
        return ResponseEntity.ok(historiaClinicaService.findAll());
    }

    @GetMapping("/mascota/{mascotaId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO') and hasAuthority('READ')")
    public ResponseEntity<List<HistoriaClinica>> getByMascota(@PathVariable Long mascotaId) {
        return ResponseEntity.ok(historiaClinicaService.findByMascotaId(mascotaId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO') and hasAuthority('READ')")
    public ResponseEntity<HistoriaClinica> getHistoriaClinicaById(@PathVariable Long id) {
        return historiaClinicaService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO') and hasAuthority('CREATE')")
    public ResponseEntity<HistoriaClinica> createHistoriaClinica(@RequestBody HistoriaClinicaDTO dto) {
        return new ResponseEntity<>(historiaClinicaService.save(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO') and hasAuthority('UPDATE')")
    public ResponseEntity<HistoriaClinica> updateHistoriaClinica(@PathVariable Long id,
                                                                 @RequestBody HistoriaClinicaDTO dto) {
        return ResponseEntity.ok(historiaClinicaService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('DELETE')")
    public ResponseEntity<Void> deleteHistoriaClinica(@PathVariable Long id) {
        historiaClinicaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
