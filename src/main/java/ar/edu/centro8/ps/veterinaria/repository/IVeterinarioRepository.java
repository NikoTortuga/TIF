package ar.edu.centro8.ps.veterinaria.repository;

import ar.edu.centro8.ps.veterinaria.model.Veterinario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IVeterinarioRepository extends JpaRepository<Veterinario, Long> {
    Optional<Veterinario> findByMatricula(String matricula);
    List<Veterinario> findByActivoTrue();
}
