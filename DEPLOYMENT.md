# Despliegue

## Docker local

Requisitos: Docker Desktop.

```bash
cd veterinaria
docker compose up --build
```

Abrir `http://localhost:8080`.
MySQL quedará disponible en `localhost:3307`.

Para detener y conservar datos:

```bash
docker compose down
```

Para borrar también el volumen de MySQL:

```bash
docker compose down -v
```

## Render + MySQL

1. Crear una base MySQL administrada o un servicio compatible y obtener `DB_URL`, `DB_USER` y `DB_PASSWORD`.
2. Crear un **Web Service** en Render desde el repositorio de GitHub.
3. Configurar:
   - Runtime: Docker
   - Dockerfile: `Dockerfile`
   - Puerto: `8080`
4. Configurar las variables de entorno:
   - `DB_URL`
   - `DB_USER`
   - `DB_PASSWORD`
   - `PRIVATE_KEY` (cadena aleatoria larga)
   - `USER_GENERATOR`
   - `GH_CLIENT_ID` y `GH_CLIENT_SECRET` si se usa GitHub OAuth2
   - `GOOGLE_CLIENT_ID` y `GOOGLE_CLIENT_SECRET` si se usa Google OAuth2
5. Registrar en GitHub/Google el callback HTTPS real del servicio:
   - GitHub: `https://<host>/login/oauth2/code/github`
   - Google: `https://<host>/login/oauth2/code/google`
6. Desplegar y comprobar `/decirhola`.

## GitHub

```bash
git init
git add .
git commit -m "feat: complete veterinary TIF application"
git branch -M main
git remote add origin https://github.com/<usuario>/<repositorio>.git
git push -u origin main
```
