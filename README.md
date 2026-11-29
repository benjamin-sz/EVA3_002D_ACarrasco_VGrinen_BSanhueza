# CompraSegura API

Backend REST del portal CompraSegura (Desarrollo Fullstack II, sección 002D).
**Spring Boot 3.3 · Java 17 · MySQL 8 · Spring Security + JWT**

Reemplaza los datos simulados del frontend (`productos.js`, `carrito.js`, `cuentas.js` y `localStorage`)
por una API con base de datos real y autenticación.

## Requisitos

- JDK 17 o 21 y Maven 3.9+
- MySQL 8 (instalado en su equipo, o RDS en AWS)

## Ejecutar en local

```bash
# 1. MySQL 8 en marcha, con la base y el usuario (una sola vez):
#    mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS comprasegura; \
#      CREATE USER IF NOT EXISTS 'comprasegura'@'localhost' IDENTIFIED BY 'comprasegura'; \
#      GRANT ALL ON comprasegura.* TO 'comprasegura'@'localhost';"

# 2. Variables de entorno (ver .env.example)
export DB_URL="jdbc:mysql://localhost:3306/comprasegura?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago"
export DB_USER=comprasegura
export DB_PASS=comprasegura
export JWT_SECRET="$(openssl rand -base64 48)"
export ADMIN_PASSWORD='Admin1234'          # clave del administrador inicial

# 3. Arrancar
mvn spring-boot:run
```

La API queda en `http://localhost:8080`. Al primer arranque se **crean las tablas** y se carga el
catálogo inicial (5 categorías, 5 proveedores, 10 productos, los mismos de `productos.js`) y el usuario
administrador `admin@comprasegura.cl` con la clave de `ADMIN_PASSWORD`.

Comprobar: `curl http://localhost:8080/api/health` y `curl http://localhost:8080/api/productos`.

## Variables de entorno

| Variable | Obligatoria | Descripción |
|---|---|---|
| `JWT_SECRET` | **Sí** | Clave de firma en Base64, mínimo 32 bytes. `openssl rand -base64 48`. Si falta, la app no arranca. |
| `DB_URL` / `DB_USER` / `DB_PASS` | Sí en prod | Conexión a MySQL. |
| `ADMIN_PASSWORD` | Recomendada | Si está vacía no se crea el administrador (y nadie podrá aprobar proveedores). |
| `ADMIN_EMAIL` | No | Por defecto `admin@comprasegura.cl`. |
| `JWT_EXPIRATION_MINUTES` | No | Duración del token. Por defecto 120. |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes del frontend separados por coma. Por defecto `http://localhost:5173`. |
| `DDL_AUTO` | No | `update` (defecto). En producción real conviene `validate` + migraciones (Flyway). |
| `PORT` | No | Por defecto 8080. |

## Roles

| Rol | Cómo se obtiene | Puede |
|---|---|---|
| `CLIENTE` | `POST /api/auth/registro-cliente` (activo al instante) | Carrito, pedidos |
| `PROVEEDOR` | `POST /api/auth/registro-proveedor` (queda **PENDIENTE** hasta que el admin apruebe) | Todo lo del cliente + crear/editar/borrar **sus** productos |
| `ADMIN` | Creado al arrancar | Todo + aprobar/rechazar proveedores y gestionar cualquier producto |

## Endpoints

Autenticación: cabecera `Authorization: Bearer <token>`.

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | `{correo, clave}` → `{token, tipo, expiraEnMinutos, usuario}` |
| POST | `/api/auth/registro-proveedor` | Público | Formulario de `Registro.jsx`. 201 / 400 / 409 |
| POST | `/api/auth/registro-cliente` | Público | `{nombre, correo, clave}` |
| GET | `/api/auth/me` | Token | Usuario del token |
| GET | `/api/productos?categoria=&rut=` | Público | Catálogo (filtros opcionales) |
| GET | `/api/productos/{codigo}` | Público | Detalle (404 si no existe) |
| POST | `/api/productos` | Proveedor / Admin | Crea (código `P011`, `P012`… automático) |
| PUT | `/api/productos/{codigo}` | Dueño / Admin | Edita |
| DELETE | `/api/productos/{codigo}` | Dueño / Admin | Elimina |
| GET | `/api/categorias` · `/api/proveedores` · `/api/regiones` | Público | Listas de apoyo |
| GET | `/api/carrito` | Token | `{items, cantidadTotal, total}` |
| POST | `/api/carrito/items` | Token | `{codigo}` suma 1 unidad |
| PUT | `/api/carrito/items/{codigo}` | Token | `{cantidad}` (se ajusta entre 1 y el stock) |
| DELETE | `/api/carrito/items/{codigo}` · `/api/carrito` | Token | Quitar uno / vaciar |
| POST | `/api/pedidos` | Token | "Pagar": crea el pedido, descuenta stock, vacía el carrito |
| GET | `/api/pedidos` · `/api/pedidos/{id}` | Token | Historial propio |
| GET | `/api/admin/cuentas?estado=PENDIENTE` | Admin | Solicitudes de proveedores |
| PUT | `/api/admin/cuentas/{id}/aprobar` · `/rechazar` | Admin | Cambia el estado |
| GET | `/api/health` | Público | `{"status":"UP"}` |

Errores: siempre `{ status, mensaje, errores?, timestamp }`; `errores` es `{campo: mensaje}` en los 400 de validación.
Códigos usados: 400 datos inválidos · 401 sin sesión / token inválido · 403 sin permiso o cuenta pendiente ·
404 no existe · 409 duplicado o sin stock.

### Prueba rápida con curl

```bash
# Login del admin
TOKEN=$(curl -s localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"correo":"admin@comprasegura.cl","clave":"Admin1234"}' | jq -r .token)

# Registrar proveedor y verlo pendiente
curl -s localhost:8080/api/auth/registro-proveedor -H 'Content-Type: application/json' -d '{
  "rut":"123456785","nombre":"Mi Empresa","correo":"contacto@miempresa.cl","telefono":"+56 912345678",
  "categoria":"CAT001","dias":5,"region":"Region Metropolitana de Santiago","comuna":"Santiago",
  "direccion":"Calle 123","clave":"Prov12345"}'
curl -s localhost:8080/api/admin/cuentas?estado=PENDIENTE -H "Authorization: Bearer $TOKEN"
curl -s -X PUT localhost:8080/api/admin/cuentas/2/aprobar -H "Authorization: Bearer $TOKEN"
```

## Cómo funciona JWT aquí

1. `POST /api/auth/login` verifica la clave (BCrypt) y devuelve un token firmado (HS256+) con id, correo y rol.
2. El frontend lo guarda y lo envía en cada petición.
3. `JwtAuthFilter` valida firma y expiración y **recarga el usuario desde la BD**: si el admin rechaza una
   cuenta, su token deja de servir de inmediato.
4. `SecurityConfig` define qué rutas son públicas y cuáles exigen rol. Sin estado de sesión en el servidor.

## Pruebas

```bash
mvn test        # usa H2 en memoria, no necesita MySQL
```

Cubren el validador de RUT y el flujo completo: catálogo público, 401/403, registro → aprobación → login →
CRUD de productos propios, y carrito → compra → descuento de stock.

## Despliegue en AWS EC2

Arquitectura sugerida:

```
Internet ─80/443─▶ EC2 frontend (Nginx: estáticos + proxy /api) ─8080─▶ EC2 backend (este jar) ─3306─▶ RDS MySQL
```

**Security Groups** (lo más importante): frontend abre 80/443 al mundo · backend abre 8080 **solo al SG del
frontend** · RDS abre 3306 **solo al SG del backend**. Así el backend y la BD nunca quedan expuestos.

**1. Base de datos.** Cree un RDS MySQL 8 con la base inicial `comprasegura`.

**2. Compilar y subir el jar** (desde su PC):
```bash
mvn clean package -DskipTests
scp target/comprasegura-api-1.0.0.jar ec2-user@IP_BACKEND:/tmp/comprasegura-api.jar
```

**3. En la EC2 del backend** (Amazon Linux 2023):
```bash
sudo dnf install -y java-17-amazon-corretto-headless
sudo useradd -r -s /sbin/nologin comprasegura
sudo mkdir -p /opt/comprasegura && sudo mv /tmp/comprasegura-api.jar /opt/comprasegura/
sudo chown -R comprasegura: /opt/comprasegura

# Variables (formato CLAVE=valor, sin "export"):
sudo tee /etc/comprasegura.env >/dev/null <<'ENV'
DB_URL=jdbc:mysql://ENDPOINT-RDS:3306/comprasegura?useSSL=true&serverTimezone=America/Santiago
DB_USER=admin
DB_PASS=...
JWT_SECRET=...            # openssl rand -base64 48
ADMIN_PASSWORD=...
ENV
sudo chmod 600 /etc/comprasegura.env

sudo cp deploy/comprasegura.service /etc/systemd/system/
sudo systemctl daemon-reload && sudo systemctl enable --now comprasegura
journalctl -u comprasegura -f          # ver logs
curl localhost:8080/api/health
```

**4. En la EC2 del frontend**: instale Nginx, copie `deploy/nginx-frontend.conf` (cambie `IP_PRIVADA_BACKEND`),
publique el `dist/` del frontend. Detalle en `INTEGRACION_FRONTEND.md`.

Para HTTPS use un dominio + Let's Encrypt (`certbot --nginx`) o un Application Load Balancer con ACM.

## Decisiones y límites a tener presentes

- **El carrito ahora es por usuario y vive en la BD**, por eso exige iniciar sesión (el frontend actual no tenía login).
- **Stock**: a diferencia del frontend, el backend también impide agregar más unidades que el stock, y al pagar
  descuenta con una operación atómica (dos compras simultáneas no pueden vender de más).
- **Clave de 8 a 10 caracteres** porque así lo exige el formulario/ERS; el backend lo repite. Un máximo tan bajo
  limita la seguridad: si el equipo lo acepta, conviene subirlo (p. ej. a 64) en `Reglas.CLAVE` y en `validaciones.js`.
- El token se guarda en `localStorage` del navegador (simple, pero expuesto si hubiera XSS). Es una decisión
  razonable para este alcance; la alternativa es cookie `HttpOnly`.
- No hay refresh token: al expirar (2 h) el usuario vuelve a iniciar sesión.
- `ddl-auto=update` es cómodo para desarrollo; para producción real use migraciones.
- Los códigos de producto se generan con "máximo + 1": adecuado para este volumen, no para alta concurrencia de altas.
