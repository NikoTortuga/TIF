const API = "/api";
let token = sessionStorage.getItem("jwt") || "";
let currentUser = null;

const elements = {
    loginSection: document.getElementById("loginSection"),
    dashboardSection: document.getElementById("dashboardSection"),
    navUserInfo: document.getElementById("navUserInfo"),
    alertContainer: document.getElementById("alertContainer")
};

function alert(message, type = "danger") {
    elements.alertContainer.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            ${escapeHtml(message)}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>`;
}

function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

async function api(path, options = {}) {
    const headers = Object.assign({}, options.headers || {}, {
        "Authorization": `Bearer ${token}`
    });
    if (options.body) headers["Content-Type"] = "application/json";

    const response = await fetch(path, { ...options, headers });
    if (!response.ok) {
        let message = `Error ${response.status}`;
        try {
            const body = await response.json();
            message = body.message || body.error || message;
        } catch (_) {
            message = await response.text() || message;
        }
        throw new Error(message);
    }
    if (response.status === 204) return null;
    return response.json();
}

function decodePayload() {
    try {
        const base64 = token.split(".")[1].replaceAll("-", "+").replaceAll("_", "/");
        return JSON.parse(atob(base64));
    } catch (_) {
        return {};
}
}

async function login(username, password) {
    const response = await fetch("/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password })
    });
    if (!response.ok) throw new Error("Usuario o contraseña incorrectos");
    const data = await response.json();
    token = data.jwt;
    sessionStorage.setItem("jwt", token);
    await showDashboard();
}

async function showDashboard() {
    try {
        currentUser = await api("/auth/me");
        elements.loginSection.classList.add("d-none");
        elements.dashboardSection.classList.remove("d-none");
        elements.navUserInfo.classList.remove("d-none");
        elements.navUserInfo.classList.add("d-flex");
        document.getElementById("navUsername").textContent = currentUser.username;
        document.getElementById("navRoles").innerHTML =
            currentUser.roles.map(role => `<span class="badge bg-info text-dark">${escapeHtml(role)}</span>`).join("");
        document.getElementById("permissionsBadges").innerHTML =
            currentUser.permissions.map(permission =>
                `<span class="badge rounded-pill text-bg-secondary">${escapeHtml(permission)}</span>`
            ).join("");
        await refreshAll();
    } catch (error) {
        logout();
        alert(error.message);
    }
}

function logout() {
    token = "";
    currentUser = null;
    sessionStorage.removeItem("jwt");
    elements.dashboardSection.classList.add("d-none");
    elements.loginSection.classList.remove("d-none");
    elements.navUserInfo.classList.add("d-none");
    elements.navUserInfo.classList.remove("d-flex");
}

async function refreshAll() {
    await Promise.allSettled([
        loadVeterinarios(),
        loadMascotas(),
        loadTurnos(),
        loadHistorias(),
        loadUsers(),
        loadRolesAndPermissions()
    ]);
}

async function loadVeterinarios() {
    try {
        const rows = await api(`${API}/veterinarios`);
        document.getElementById("veterinariosTableBody").innerHTML = rows.map(row => `
            <tr>
                <td>${row.id}</td>
                <td>${escapeHtml(row.nombre)} ${escapeHtml(row.apellido)}</td>
                <td>${escapeHtml(row.matricula)}</td>
                <td>${escapeHtml(row.especialidad)}</td>
                <td>${escapeHtml(row.telefono)}</td>
                <td><span class="badge ${row.activo ? "text-bg-success" : "text-bg-secondary"}">${row.activo ? "Activo" : "Inactivo"}</span></td>
                <td class="text-end">
                    ${can("UPDATE") ? `<button class="btn btn-outline-primary btn-sm" onclick="editVeterinario(${row.id})">Editar</button>` : ""}
                    ${can("DELETE") ? `<button class="btn btn-outline-danger btn-sm" onclick="deleteEntity('/api/veterinarios', ${row.id}, refreshAll)">Eliminar</button>` : ""}
                </td>
            </tr>`).join("");
    } catch (error) {
        document.getElementById("veterinariosTableBody").innerHTML = noticeRow(error.message);
    }
}

async function loadMascotas() {
    try {
        const rows = await api(`${API}/mascotas`);
        document.getElementById("mascotasTableBody").innerHTML = rows.map(row => `
            <tr>
                <td>${row.id}</td>
                <td>${escapeHtml(row.nombre)}</td>
                <td>${escapeHtml(row.especie)} / ${escapeHtml(row.raza)}</td>
                <td>${escapeHtml(row.fechaNacimiento || "")}</td>
                <td>${escapeHtml(row.duenoNombre)}</td>
                <td>${escapeHtml(row.duenoTelefono)}</td>
                <td class="text-end">
                    ${can("UPDATE") ? `<button class="btn btn-outline-primary btn-sm" onclick="editMascota(${row.id})">Editar</button>` : ""}
                    ${can("DELETE") ? `<button class="btn btn-outline-danger btn-sm" onclick="deleteEntity('/api/mascotas', ${row.id}, refreshAll)">Eliminar</button>` : ""}
                </td>
            </tr>`).join("");
    } catch (error) {
        document.getElementById("mascotasTableBody").innerHTML = noticeRow(error.message);
    }
}

async function loadTurnos() {
    try {
        const rows = await api(`${API}/turnos`);
        document.getElementById("turnosTableBody").innerHTML = rows.map(row => `
            <tr>
                <td>${row.id}</td>
                <td>${escapeHtml(row.fechaHora || "")}</td>
                <td>${escapeHtml(row.estado)}</td>
                <td>${escapeHtml(row.motivoConsulta)}</td>
                <td>${escapeHtml(row.veterinario?.apellido + " " + row.veterinario?.nombre)}</td>
                <td>${escapeHtml(row.mascota?.nombre)}</td>
                <td class="text-end">
                    ${can("UPDATE") ? `<button class="btn btn-outline-primary btn-sm" onclick="editTurno(${row.id})">Editar</button>` : ""}
                    ${can("DELETE") ? `<button class="btn btn-outline-danger btn-sm" onclick="deleteEntity('/api/turnos', ${row.id}, refreshAll)">Eliminar</button>` : ""}
                </td>
            </tr>`).join("");
    } catch (error) {
        document.getElementById("turnosTableBody").innerHTML = noticeRow(error.message);
    }
}

async function loadHistorias() {
    try {
        const rows = await api(`${API}/historias-clinicas`);
        document.getElementById("historiasTableBody").innerHTML = rows.map(row => `
            <tr>
                <td>${row.id}</td>
                <td>${escapeHtml(row.mascota?.nombre)}</td>
                <td>${row.peso}</td>
                <td>${escapeHtml(row.alergias)}</td>
                <td>${escapeHtml(row.vacunas)}</td>
                <td>${escapeHtml(row.observaciones)}</td>
                <td class="text-end">${can("DELETE") ? `<button class="btn btn-outline-danger btn-sm" onclick="deleteEntity('/api/historias-clinicas', ${row.id}, refreshAll)">Eliminar</button>` : ""}</td>
            </tr>`).join("");
    } catch (error) {
        document.getElementById("historiasTableBody").innerHTML = noticeRow(error.message);
        document.getElementById("historiasNotice").classList.remove("d-none");
        document.getElementById("historiasNotice").innerHTML = `<div class="alert alert-warning mb-0">${escapeHtml(error.message)}</div>`;
    }
}

async function loadUsers() {
    try {
        const rows = await api(`${API}/users`);
        document.getElementById("usersTableBody").innerHTML = rows.map(row => `
            <tr>
                <td>${row.id}</td>
                <td>${escapeHtml(row.username)}</td>
                <td>${escapeHtml(row.email)}</td>
                <td>${escapeHtml(row.provider)}</td>
                <td>${(row.rolesList || []).map(role => escapeHtml(role.role)).join(", ")}</td>
                <td class="text-end">${can("DELETE") ? `<button class="btn btn-outline-danger btn-sm" onclick="deleteEntity('/api/users', ${row.id}, refreshAll)">Eliminar</button>` : ""}</td>
            </tr>`).join("");
    } catch (error) {
        document.getElementById("usersTableBody").innerHTML = noticeRow(error.message);
    }
}

async function loadRolesAndPermissions() {
    try {
        if (can("READ") && currentUser.roles.includes("ADMINISTRADOR")) {
            const [roles, permissions] = await Promise.all([
                api(`${API}/roles`),
                api(`${API}/permissions`)
            ]);
            document.getElementById("rolesList").innerHTML =
                roles.map(role => `<li class="list-group-item d-flex justify-content-between">${escapeHtml(role.role)}<span class="badge text-bg-primary">${(role.permissionsList || []).length}</span></li>`).join("");
            document.getElementById("permissionsList").innerHTML =
                permissions.map(permission => `<li class="list-group-item">${escapeHtml(permission.permissionName)}</li>`).join("");
        }
    } catch (_) {}
}

function noticeRow(message) {
    return `<tr><td colspan="7" class="text-muted py-3">${escapeHtml(message)}</td></tr>`;
}

function can(permission) {
    return currentUser?.permissions?.includes(permission);
}

async function deleteEntity(path, id, after) {
    if (!confirm("¿Confirmar eliminación?")) return;
    try {
        await api(`${path}/${id}`, { method: "DELETE" });
        alert("Registro eliminado.", "success");
        await after();
    } catch (error) {
        alert(error.message);
    }
}

function openModal(title, fields, submit) {
    const modalBody = document.getElementById("appModalBody");
    modalBody.innerHTML = `
        <form id="modalForm">
            ${fields}
            <div class="text-end mt-3">
                <button type="submit" class="btn btn-success">Guardar</button>
            </div>
        </form>`;
    document.getElementById("appModalTitle").textContent = title;
    document.getElementById("modalForm").addEventListener("submit", submit);
    bootstrap.Modal.getOrCreateInstance(document.getElementById("appModal")).show();
}

function closeModal() {
    bootstrap.Modal.getOrCreateInstance(document.getElementById("appModal")).hide();
}

async function editVeterinario(id) {
    const item = await api(`${API}/veterinarios/${id}`);
    openModal("Editar veterinario", `
        <input class="form-control mb-2" name="nombre" placeholder="Nombre" value="${escapeHtml(item.nombre)}" required>
        <input class="form-control mb-2" name="apellido" placeholder="Apellido" value="${escapeHtml(item.apellido)}" required>
        <input class="form-control mb-2" name="matricula" placeholder="Matrícula" value="${escapeHtml(item.matricula)}" required>
        <input class="form-control mb-2" name="especialidad" placeholder="Especialidad" value="${escapeHtml(item.especialidad)}">
        <input class="form-control mb-2" name="telefono" placeholder="Teléfono" value="${escapeHtml(item.telefono)}">
        <select class="form-select" name="activo"><option value="true" ${item.activo ? "selected" : ""}>Activo</option><option value="false" ${!item.activo ? "selected" : ""}>Inactivo</option></select>
    `, async event => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(event.currentTarget));
        data.activo = data.activo === "true";
        await saveEntity(`${API}/veterinarios/${id}`, "PUT", data, refreshAll);
    });
}

async function editMascota(id) {
    const item = await api(`${API}/mascotas/${id}`);
    openModal("Editar mascota", `
        <input class="form-control mb-2" name="nombre" placeholder="Nombre" value="${escapeHtml(item.nombre)}" required>
        <input class="form-control mb-2" name="especie" placeholder="Especie" value="${escapeHtml(item.especie)}">
        <input class="form-control mb-2" name="raza" placeholder="Raza" value="${escapeHtml(item.raza)}">
        <input class="form-control mb-2" name="fechaNacimiento" type="date" value="${escapeHtml(item.fechaNacimiento || "")}">
        <input class="form-control mb-2" name="duenoNombre" placeholder="Dueño" value="${escapeHtml(item.duenoNombre)}">
        <input class="form-control" name="duenoTelefono" placeholder="Teléfono" value="${escapeHtml(item.duenoTelefono)}">
    `, async event => {
        event.preventDefault();
        await saveEntity(`${API}/mascotas/${id}`, "PUT", Object.fromEntries(new FormData(event.currentTarget)), refreshAll);
    });
}

async function editTurno(id) {
    const item = await api(`${API}/turnos/${id}`);
    openModal("Editar turno", `
        <select class="form-select mb-2" name="estado">
            ${["PENDIENTE", "CONFIRMADO", "ATENDIDO", "CANCELADO"].map(v => `<option ${item.estado === v ? "selected" : ""}>${v}</option>`).join("")}
        </select>
        <input class="form-control" name="motivoConsulta" placeholder="Motivo" value="${escapeHtml(item.motivoConsulta)}">
    `, async event => {
        event.preventDefault();
        await saveEntity(`${API}/turnos/${id}`, "PUT", Object.fromEntries(new FormData(event.currentTarget)), refreshAll);
    });
}

async function saveEntity(path, method, data, after) {
    try {
        await api(path, { method, body: JSON.stringify(data) });
        closeModal();
        alert("Cambios guardados.", "success");
        await after();
    } catch (error) {
        alert(error.message);
    }
}

document.getElementById("loginForm").addEventListener("submit", async event => {
    event.preventDefault();
    try {
        await login(document.getElementById("loginUsername").value, document.getElementById("loginPassword").value);
    } catch (error) {
        alert(error.message);
    }
});

document.querySelectorAll(".quick-login").forEach(button => {
    button.addEventListener("click", () => {
        document.getElementById("loginUsername").value = button.dataset.user;
        document.getElementById("loginPassword").value = "1234";
    });
});

document.getElementById("btnLogout").addEventListener("click", logout);
document.getElementById("btnRefreshAll").addEventListener("click", refreshAll);
document.getElementById("btnShowToken").addEventListener("click", () => {
    openModal("Token JWT", `<textarea class="form-control jwt-box" rows="6" readonly>${escapeHtml(token)}</textarea>`, event => event.preventDefault());
});

document.getElementById("btnNewMascota").addEventListener("click", () => {
    openModal("Nueva mascota", `
        <input class="form-control mb-2" name="nombre" placeholder="Nombre" required>
        <input class="form-control mb-2" name="especie" placeholder="Especie">
        <input class="form-control mb-2" name="raza" placeholder="Raza">
        <input class="form-control mb-2" name="fechaNacimiento" type="date">
        <input class="form-control mb-2" name="duenoNombre" placeholder="Dueño">
        <input class="form-control" name="duenoTelefono" placeholder="Teléfono">
    `, async event => {
        event.preventDefault();
        await saveEntity(`${API}/mascotas`, "POST", Object.fromEntries(new FormData(event.currentTarget)), refreshAll);
    });
});

document.getElementById("btnNewVeterinario").addEventListener("click", () => {
    openModal("Nuevo veterinario", `
        <input class="form-control mb-2" name="nombre" placeholder="Nombre" required>
        <input class="form-control mb-2" name="apellido" placeholder="Apellido" required>
        <input class="form-control mb-2" name="matricula" placeholder="Matrícula" required>
        <input class="form-control mb-2" name="especialidad" placeholder="Especialidad">
        <input class="form-control mb-2" name="telefono" placeholder="Teléfono">
        <select class="form-select" name="activo"><option value="true">Activo</option><option value="false">Inactivo</option></select>
    `, async event => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(event.currentTarget));
        data.activo = data.activo === "true";
        await saveEntity(`${API}/veterinarios`, "POST", data, refreshAll);
    });
});

document.getElementById("btnNewTurno").addEventListener("click", async () => {
    try {
        const [veterinarios, mascotas] = await Promise.all([
            api(`${API}/veterinarios`),
            api(`${API}/mascotas`)
        ]);
        openModal("Nuevo turno", `
            <input class="form-control mb-2" name="fechaHora" type="datetime-local" required>
            <select class="form-select mb-2" name="estado">
                ${["PENDIENTE", "CONFIRMADO", "ATENDIDO", "CANCELADO"].map(v => `<option>${v}</option>`).join("")}
            </select>
            <input class="form-control mb-2" name="motivoConsulta" placeholder="Motivo de consulta">
            <select class="form-select mb-2" name="veterinarioId" required>
                ${veterinarios.map(v => `<option value="${v.id}">${escapeHtml(v.nombre)} ${escapeHtml(v.apellido)}</option>`).join("")}
            </select>
            <select class="form-select" name="mascotaId" required>
                ${mascotas.map(m => `<option value="${m.id}">${escapeHtml(m.nombre)}</option>`).join("")}
            </select>
        `, async event => {
            event.preventDefault();
            const data = Object.fromEntries(new FormData(event.currentTarget));
            data.veterinarioId = Number(data.veterinarioId);
            data.mascotaId = Number(data.mascotaId);
            if (data.fechaHora) data.fechaHora = new Date(data.fechaHora).toISOString();
            await saveEntity(`${API}/turnos`, "POST", data, refreshAll);
        });
    } catch (error) {
        alert(error.message);
    }
});

document.getElementById("btnNewHistoria").addEventListener("click", async () => {
    try {
        const mascotas = await api(`${API}/mascotas`);
        openModal("Nueva historia clínica", `
            <select class="form-select mb-2" name="mascotaId" required>
                ${mascotas.map(m => `<option value="${m.id}">${escapeHtml(m.nombre)}</option>`).join("")}
            </select>
            <input class="form-control mb-2" name="peso" type="number" step="0.1" placeholder="Peso (kg)">
            <input class="form-control mb-2" name="alergias" placeholder="Alergias">
            <input class="form-control mb-2" name="vacunas" placeholder="Vacunas">
            <textarea class="form-control" name="observaciones" placeholder="Observaciones"></textarea>
        `, async event => {
            event.preventDefault();
            const data = Object.fromEntries(new FormData(event.currentTarget));
            data.mascotaId = Number(data.mascotaId);
            data.peso = data.peso ? Number(data.peso) : null;
            await saveEntity(`${API}/historias-clinicas`, "POST", data, refreshAll);
        });
    } catch (error) {
        alert(error.message);
    }
});

const hashParams = new URLSearchParams(location.hash.replace(/^#/, ""));
if (hashParams.get("oauth2Token")) {
    token = hashParams.get("oauth2Token");
    sessionStorage.setItem("jwt", token);
    history.replaceState(null, "", location.pathname);
}

if (token) showDashboard();
