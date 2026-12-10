package ar.edu.centro8.ps.veterinaria;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VeterinariaApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper mapper = new ObjectMapper();

	private String tokenAdmin;
	private String tokenVetCarlos;
	private String tokenVetMaria;
	private String tokenRecepcionista;
	private String tokenCliente;

	@BeforeEach
	void setUp() throws Exception {
		tokenAdmin = obtainToken("admin", "1234");
		tokenVetCarlos = obtainToken("vet.carlos", "1234");
		tokenVetMaria = obtainToken("vet.maria", "1234");
		tokenRecepcionista = obtainToken("recep.laura", "1234");
		tokenCliente = obtainToken("cliente.ana", "1234");
	}

	private String obtainToken(String username, String password) throws Exception {
		String body = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
		MvcResult result = mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode node = mapper.readTree(result.getResponse().getContentAsString());
		return node.get("jwt").asText();
	}

	@Test
	void testAutenticacionFallida() throws Exception {
		mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void testPermisosCliente() throws Exception {
		// Cliente puede consultar veterinarios, mascotas y turnos -> 200 OK
		mockMvc.perform(get("/api/veterinarios")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/mascotas")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/turnos")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isOk());

		// Cliente NO puede leer historias clinicas -> 403 Forbidden
		mockMvc.perform(get("/api/historias-clinicas")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isForbidden());

		// Cliente NO puede crear mascotas -> 403 Forbidden
		mockMvc.perform(post("/api/mascotas")
						.header("Authorization", "Bearer " + tokenCliente)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Toby\",\"especie\":\"Perro\",\"duenoNombre\":\"Ana\"}"))
				.andExpect(status().isForbidden());

		// Cliente NO puede gestionar usuarios -> 403 Forbidden
		mockMvc.perform(get("/api/users")
						.header("Authorization", "Bearer " + tokenCliente))
				.andExpect(status().isForbidden());
	}

	@Test
	void testPermisosRecepcionista() throws Exception {
		// Recepcionista puede crear mascota -> 201 Created
		mockMvc.perform(post("/api/mascotas")
						.header("Authorization", "Bearer " + tokenRecepcionista)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Nala\",\"especie\":\"Gato\",\"raza\":\"Mestizo\",\"duenoNombre\":\"Pedro\"}"))
				.andExpect(status().isCreated());

		// Recepcionista NO puede leer historias clinicas -> 403 Forbidden
		mockMvc.perform(get("/api/historias-clinicas")
						.header("Authorization", "Bearer " + tokenRecepcionista))
				.andExpect(status().isForbidden());

		// Recepcionista NO puede crear veterinarios -> 403 Forbidden
		mockMvc.perform(post("/api/veterinarios")
						.header("Authorization", "Bearer " + tokenRecepcionista)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Luis\",\"apellido\":\"Diaz\",\"matricula\":\"MP-9999\",\"activo\":true}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void testPermisosVeterinarioYEdicionTurnos() throws Exception {
		// Veterinario puede leer y crear historias clinicas -> 200 OK / 201 Created
		mockMvc.perform(get("/api/historias-clinicas")
						.header("Authorization", "Bearer " + tokenVetCarlos))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/historias-clinicas")
						.header("Authorization", "Bearer " + tokenVetCarlos)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"alergias\":\"Polen\",\"peso\":12.4,\"vacunas\":\"Quintuple\",\"observaciones\":\"Control ok\",\"mascotaId\":1}"))
				.andExpect(status().isCreated());

		// Turno 1 pertenece a Carlos -> vet.carlos puede editarlo (200 OK)
		mockMvc.perform(put("/api/turnos/1")
						.header("Authorization", "Bearer " + tokenVetCarlos)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"ATENDIDO\",\"motivoConsulta\":\"Vacunacion completada\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("ATENDIDO"));

		// vet.maria intenta editar el turno 1 de Carlos -> 403 Forbidden
		mockMvc.perform(put("/api/turnos/1")
						.header("Authorization", "Bearer " + tokenVetMaria)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"CANCELADO\"}"))
				.andExpect(status().isForbidden());

		// Admin puede editar cualquier turno -> 200 OK
		mockMvc.perform(put("/api/turnos/1")
						.header("Authorization", "Bearer " + tokenAdmin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"CONFIRMADO\"}"))
				.andExpect(status().isOk());
	}

	@Test
	void testPermisosAdministradorTotal() throws Exception {
		String matricula = "MP-" + (System.currentTimeMillis() % 1000000);
		mockMvc.perform(post("/api/veterinarios")
						.header("Authorization", "Bearer " + tokenAdmin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Sofia\",\"apellido\":\"Rojas\",\"matricula\":\"" + matricula + "\",\"especialidad\":\"Dermatologia\",\"telefono\":\"11-4000-2222\",\"activo\":true}"))
				.andExpect(status().isCreated());

		mockMvc.perform(get("/api/users")
						.header("Authorization", "Bearer " + tokenAdmin))
				.andExpect(status().isOk());
	}

	@Test
	void testEndpointsPublicosYOAuth2() throws Exception {
		// Endpoint publico de saludo
		mockMvc.perform(get("/decirhola"))
				.andExpect(status().isOk());

		// Endpoint securizado de sesion sin auth redirige a /login
		mockMvc.perform(get("/decirholasec"))
				.andExpect(status().is3xxRedirection());

		// Endpoint de inicio OAuth2 GitHub redirige a github.com
		mockMvc.perform(get("/oauth2/authorization/github"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", containsString("github.com/login/oauth/authorize")));

		// API REST sin token -> 401 Unauthorized JSON
		mockMvc.perform(get("/api/mascotas"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));

		// /auth/me con token JWT -> 200 OK
		mockMvc.perform(get("/auth/me")
						.header("Authorization", "Bearer " + tokenAdmin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("admin"));
	}
}
