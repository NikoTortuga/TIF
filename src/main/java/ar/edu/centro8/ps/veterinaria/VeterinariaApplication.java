package ar.edu.centro8.ps.veterinaria;

import ar.edu.centro8.ps.veterinaria.model.*;
import ar.edu.centro8.ps.veterinaria.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SpringBootApplication
@EntityScan(basePackages = "ar.edu.centro8.ps.veterinaria.model")
@EnableJpaRepositories(basePackages = "ar.edu.centro8.ps.veterinaria.repository")
public class VeterinariaApplication {

	public static void main(String[] args) {
		SpringApplication.run(VeterinariaApplication.class, args);
	}

	@Bean
	public CommandLineRunner initData(
			IUserRepository userRepository,
			IRoleRepository roleRepository,
			IPermissionRepository permissionRepository,
			IVeterinarioRepository veterinarioRepository,
			IMascotaRepository mascotaRepository,
			ITurnoRepository turnoRepository,
			IHistoriaClinicaRepository historiaClinicaRepository,
			PasswordEncoder passwordEncoder) {
		return args -> {
			// 1. Obtener o crear permisos de forma idempotente
			Permission pRead = permissionRepository.findByPermissionName("READ")
					.orElseGet(() -> permissionRepository.save(new Permission(null, "READ")));
			Permission pCreate = permissionRepository.findByPermissionName("CREATE")
					.orElseGet(() -> permissionRepository.save(new Permission(null, "CREATE")));
			Permission pUpdate = permissionRepository.findByPermissionName("UPDATE")
					.orElseGet(() -> permissionRepository.save(new Permission(null, "UPDATE")));
			Permission pDelete = permissionRepository.findByPermissionName("DELETE")
					.orElseGet(() -> permissionRepository.save(new Permission(null, "DELETE")));

			// 2. Obtener o crear roles
			Role roleAdmin = roleRepository.findByRole("ADMINISTRADOR")
					.orElseGet(() -> roleRepository.save(new Role(null, "ADMINISTRADOR", new HashSet<>(Set.of(pRead, pCreate, pUpdate, pDelete)))));
			Role roleVeterinario = roleRepository.findByRole("VETERINARIO")
					.orElseGet(() -> roleRepository.save(new Role(null, "VETERINARIO", new HashSet<>(Set.of(pRead, pCreate, pUpdate)))));
			Role roleRecepcionista = roleRepository.findByRole("RECEPCIONISTA")
					.orElseGet(() -> roleRepository.save(new Role(null, "RECEPCIONISTA", new HashSet<>(Set.of(pRead, pCreate, pUpdate)))));
			Role roleCliente = roleRepository.findByRole("CLIENTE")
					.orElseGet(() -> roleRepository.save(new Role(null, "CLIENTE", new HashSet<>(Set.of(pRead)))));

			// 3. Crear usuarios locales si no existen
			if (userRepository.findUserEntityByUsername("admin").isEmpty()) {
				userRepository.save(new UserSec(null, "admin", passwordEncoder.encode("1234"),
						"admin@veterinaria.com", "LOCAL", null,
						true, true, true, true, Set.of(roleAdmin)));
			}
			if (userRepository.findUserEntityByUsername("vet.carlos").isEmpty()) {
				userRepository.save(new UserSec(null, "vet.carlos", passwordEncoder.encode("1234"),
						"carlos.perez@veterinaria.com", "LOCAL", null,
						true, true, true, true, Set.of(roleVeterinario)));
			}
			if (userRepository.findUserEntityByUsername("vet.maria").isEmpty()) {
				userRepository.save(new UserSec(null, "vet.maria", passwordEncoder.encode("1234"),
						"maria.lopez@veterinaria.com", "LOCAL", null,
						true, true, true, true, Set.of(roleVeterinario)));
			}
			if (userRepository.findUserEntityByUsername("recep.laura").isEmpty()) {
				userRepository.save(new UserSec(null, "recep.laura", passwordEncoder.encode("1234"),
						"laura.gomez@veterinaria.com", "LOCAL", null,
						true, true, true, true, Set.of(roleRecepcionista)));
			}
			if (userRepository.findUserEntityByUsername("cliente.ana").isEmpty()) {
				userRepository.save(new UserSec(null, "cliente.ana", passwordEncoder.encode("1234"),
						"ana.diaz@correo.com", "LOCAL", null,
						true, true, true, true, Set.of(roleCliente)));
			}

			// 4. Crear Veterinarios (entidad del DER)
			Veterinario vetCarlos = veterinarioRepository.findByMatricula("MP-1001")
					.orElseGet(() -> veterinarioRepository.save(new Veterinario(
							null, true, "Perez", "MP-1001", "Carlos",
							"Clinica General", "11-4500-1001", new ArrayList<>())));
			Veterinario vetMaria = veterinarioRepository.findByMatricula("MP-1002")
					.orElseGet(() -> veterinarioRepository.save(new Veterinario(
							null, true, "Lopez", "MP-1002", "Maria",
							"Cirugia", "11-4500-1002", new ArrayList<>())));

			// 5. Crear Mascotas (entidad del DER)
			Mascota mascota1;
			Mascota mascota2;
			if (mascotaRepository.count() == 0) {
				mascota1 = mascotaRepository.save(new Mascota(
						null, "Perro", "Labrador", "Firulais",
						LocalDate.of(2021, 5, 10), "Ana Diaz", "11-5555-1111",
						new ArrayList<>(), new ArrayList<>()));
				mascota2 = mascotaRepository.save(new Mascota(
						null, "Gato", "Siames", "Mishi",
						LocalDate.of(2022, 8, 22), "Lucas Paz", "11-5555-2222",
						new ArrayList<>(), new ArrayList<>()));
			} else {
				List<Mascota> mascotas = mascotaRepository.findAll();
				mascota1 = mascotas.get(0);
				mascota2 = mascotas.size() > 1 ? mascotas.get(1) : mascotas.get(0);
			}

			// 6. Crear Turnos iniciales (entidad del DER)
			if (turnoRepository.count() == 0) {
				Turno turno1 = new Turno(
						null, EstadoTurno.CONFIRMADO, LocalDateTime.now(),
						LocalDateTime.now().plusDays(1).withHour(10).withMinute(0),
						"Control anual y vacunacion", vetCarlos, mascota1);
				Turno turno2 = new Turno(
						null, EstadoTurno.PENDIENTE, LocalDateTime.now(),
						LocalDateTime.now().plusDays(2).withHour(15).withMinute(30),
						"Revision prequirurgica", vetMaria, mascota2);
				turnoRepository.saveAll(List.of(turno1, turno2));
			}

			// 7. Crear Historias Clinicas iniciales (entidad del DER)
			if (historiaClinicaRepository.count() == 0) {
				HistoriaClinica hc1 = new HistoriaClinica(
						null, "Ninguna conocida", 28.5, "Antirrabica, Quintuple",
						LocalDateTime.now(), "Paciente saludable, buen estado general.", mascota1);
				HistoriaClinica hc2 = new HistoriaClinica(
						null, "Sensibilidad alimentaria leve", 4.2, "Triple Felina",
						LocalDateTime.now(), "Control nutricional recomendado.", mascota2);
				historiaClinicaRepository.saveAll(List.of(hc1, hc2));
			}
		};
	}
}
