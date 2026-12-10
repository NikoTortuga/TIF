package ar.edu.centro8.ps.veterinaria.service;

import ar.edu.centro8.ps.veterinaria.model.Mascota;
import ar.edu.centro8.ps.veterinaria.repository.IMascotaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MascotaService implements IMascotaService {

    @Autowired
    private IMascotaRepository mascotaRepository;

    @Override
    public List<Mascota> findAll() {
        return mascotaRepository.findAll();
    }

    @Override
    public Optional<Mascota> findById(Long id) {
        return mascotaRepository.findById(id);
    }

    @Override
    public Mascota save(Mascota mascota) {
        return mascotaRepository.save(mascota);
    }

    @Override
    public Mascota update(Long id, Mascota mascota) {
        return mascotaRepository.findById(id).map(existing -> {
            if (mascota.getNombre() != null) existing.setNombre(mascota.getNombre());
            if (mascota.getEspecie() != null) existing.setEspecie(mascota.getEspecie());
            if (mascota.getRaza() != null) existing.setRaza(mascota.getRaza());
            if (mascota.getFechaNacimiento() != null) existing.setFechaNacimiento(mascota.getFechaNacimiento());
            if (mascota.getDuenoNombre() != null) existing.setDuenoNombre(mascota.getDuenoNombre());
            if (mascota.getDuenoTelefono() != null) existing.setDuenoTelefono(mascota.getDuenoTelefono());
            return mascotaRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Mascota no encontrada con id: " + id));
    }

    @Override
    public void deleteById(Long id) {
        mascotaRepository.deleteById(id);
    }
}
