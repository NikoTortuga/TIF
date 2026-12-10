package ar.edu.centro8.ps.veterinaria.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mascotas")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String especie;

    @Column(length = 100)
    private String raza;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "dueno_nombre", nullable = false, length = 120)
    private String duenoNombre;

    @Column(name = "dueno_telefono", length = 30)
    private String duenoTelefono;

    @OneToMany(mappedBy = "mascota")
    @JsonIgnoreProperties("mascota")
    private List<Turno> turnos = new ArrayList<>();

    @OneToMany(mappedBy = "mascota")
    @JsonIgnoreProperties("mascota")
    private List<HistoriaClinica> historiasClinicas = new ArrayList<>();
}
