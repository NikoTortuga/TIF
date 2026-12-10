# Coleccion Bruno - TIF Veterinaria (JWT + OAuth2)

Esta carpeta contiene la coleccion de requests para [Bruno](https://www.usebruno.com/) que combina:
- **Flujo OAuth2 (GitHub y Google) y Form Login** (`00-OAuth2 y Sesion/`)
- **Autenticacion Stateless JWT** (`01-Autenticacion JWT/`)
- **Gestion de Usuarios, Roles y Permisos** (`02-Gestion Usuarios/`)
- **Entidades del DER Veterinaria**:
  - `03-Veterinarios/`
  - `04-Mascotas/`
  - `05-Turnos/`
  - `06-Historias Clinicas/`
- **Pruebas Generales de Seguridad** (`07-Seguridad General/`)

## Como usar

1. Abre **Bruno** -> **Open Collection** -> selecciona la carpeta `veterinaria/bruno`.
2. Selecciona el entorno **Local** en la esquina superior derecha.
3. Ejecuta las peticiones de `01-Autenticacion JWT/` para poblar automaticamente:
   - `{{token_admin}}`
   - `{{token_veterinario}}`
   - `{{token_recepcionista}}`
   - `{{token_cliente}}`
4. Tambien puedes probar el flujo OAuth2 con GitHub en `00-OAuth2 y Sesion/` o desde el navegador en `http://localhost:8080/oauth2/authorization/github` (que devuelve el JWT tras autenticar en GitHub).
