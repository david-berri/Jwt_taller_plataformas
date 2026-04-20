# FairTicket - Autenticación JWT

## Autor
**Nombre:** David Berrio Martinez

## Variables asignadas
| Variable | Valor |
|---|---|
| Puerto de Hash (interfaz) | `SecretHasher` |
| Base Path | `/api/identity` |
| Claim JWT | `userRole` |
| Propiedades YAML | `token.signing-key` / `token.ttl-ms` |

## Ejecución
```bash
docker compose up --build
```
La app queda en `http://localhost:6001`.

## Comandos cURL

### 1. Registro (ORGANIZER)
```bash
curl -X POST http://localhost:6001/api/identity/register \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"David Berrio\",\"email\":\"david@test.com\",\"password\":\"1234\",\"role\":\"ORGANIZER\"}"
```

### 2. Login
```bash
curl -X POST http://localhost:6001/api/identity/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"david@test.com\",\"password\":\"1234\"}"
```
Respuesta: `{"token":"eyJ...","userId":"...","email":"...","role":"ORGANIZER"}`

### 3. Acceso con token (crear evento como ORGANIZER)
```bash
curl -X POST http://localhost:6001/api/events \
  -H "Authorization: Bearer <PEGAR_TOKEN_AQUI>" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Concierto\",\"category\":\"CONCERT\"}"
```

### 4. Acceso denegado (403) — BUYER intentando crear evento
Registra un BUYER, haz login y usa su token:
```bash
curl -X POST http://localhost:6001/api/identity/register \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Comprador\",\"email\":\"buyer@test.com\",\"password\":\"1234\",\"role\":\"BUYER\"}"

curl -X POST http://localhost:6001/api/events \
  -H "Authorization: Bearer <TOKEN_DEL_BUYER>" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Concierto\",\"category\":\"CONCERT\"}"
```
Respuesta: **403 Forbidden**

### 5. Acceso sin token (401)
```bash
curl -X POST http://localhost:6001/api/events \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Concierto\"}"
```
