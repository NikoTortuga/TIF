package ar.edu.centro8.ps.veterinaria.controller;

import ar.edu.centro8.ps.veterinaria.model.Veterinario;
import ar.edu.centro8.ps.veterinaria.service.IVeterinarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/veterinarios")
public class VeterinarioController {

    @Autowired
    private IVeterinarioService veterinarioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO', 'RECEPCIONISTA', 'CLIENTE') and hasAuthority('READ')")
    public ResponseEntity<List<Veterinario>> getAllVeterinarios() {
        return ResponseEntity.ok(veterinarioService.findAll());
    }

    @GetMapping("/activos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO', 'RECEPCIONISTA', 'CLIENTE') and hasAuthority('READ')")
    public ResponseEntity<List<Veterinario>> getVeterinariosActivos() {
        return ResponseEntity.ok(veterinarioService.findActivos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VETERINARIO', 'RECEPCIONISTA', 'CLIENTE') and hasAuthority('READ')")
    public ResponseEntity<Veterinario> getVeterinarioById(@PathVariable Long id) {
        return veterinarioService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('CREATE')")
    public ResponseEntity<Veterinario> createVeterinario(@RequestBody Veterinario veterinario) {
        return new ResponseEntity<>(veterinarioService.save(veterinario), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('UPDATE')")
    public ResponseEntity<Veterinario> updateVeterinario(@PathVariable Long id, @RequestBody Veterinario veterinario) {
        return ResponseEntity.ok(veterinarioService.update(id, veterinario));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasAuthority('DELETE')")
    public ResponseEntity<Void> deleteVeterinario(@PathVariable Long id) {
        veterinarioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
