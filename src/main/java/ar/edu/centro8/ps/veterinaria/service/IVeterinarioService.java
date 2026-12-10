package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.model.Veterinario;

import java.util.List;
import java.util.Optional;

public interface IVeterinarioService {
    List<Veterinario> findAll();
    List<Veterinario> findActivos();
    Optional<Veterinario> findById(Long id);
    Veterinario save(Veterinario veterinario);
    Veterinario update(Long id, Veterinario veterinario);
    void deleteById(Long id);
}
