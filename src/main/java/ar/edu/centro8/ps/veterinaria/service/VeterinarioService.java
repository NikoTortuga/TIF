package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.model.Veterinario;
import ar.edu.centro8.ps.veterinaria.repository.IVeterinarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VeterinarioService implements IVeterinarioService {

    @Autowired
    private IVeterinarioRepository veterinarioRepository;

    @Override
    public List<Veterinario> findAll() {
        return veterinarioRepository.findAll();
    }

    @Override
    public List<Veterinario> findActivos() {
        return veterinarioRepository.findByActivoTrue();
    }

    @Override
    public Optional<Veterinario> findById(Long id) {
        return veterinarioRepository.findById(id);
    }

    @Override
    public Veterinario save(Veterinario veterinario) {
        if (veterinario.getActivo() == null) {
            veterinario.setActivo(true);
        }
        return veterinarioRepository.save(veterinario);
    }

    @Override
    public Veterinario update(Long id, Veterinario veterinario) {
        return veterinarioRepository.findById(id).map(existing -> {
            if (veterinario.getNombre() != null) existing.setNombre(veterinario.getNombre());
            if (veterinario.getApellido() != null) existing.setApellido(veterinario.getApellido());
            if (veterinario.getMatricula() != null) existing.setMatricula(veterinario.getMatricula());
            if (veterinario.getEspecialidad() != null) existing.setEspecialidad(veterinario.getEspecialidad());
            if (veterinario.getTelefono() != null) existing.setTelefono(veterinario.getTelefono());
            if (veterinario.getActivo() != null) existing.setActivo(veterinario.getActivo());
            return veterinarioRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Veterinario no encontrado con id: " + id));
    }

    @Override
    public void deleteById(Long id) {
        veterinarioRepository.deleteById(id);
    }
}
