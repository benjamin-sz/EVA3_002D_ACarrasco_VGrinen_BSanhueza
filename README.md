# CompraSegura - Evaluación Parcial 3 - BACKEND

Portal de abastecimiento que conecta a una empresa con sus proveedores. Esta entrega
corresponde a la parte del BackEnd del proyecto de CompraSegura: una **API REST** con Spring Boot
conectada a MySQL, documentada en **Swagger**, y un **gateway (portal)** que actúa como
puerta de entrada hacia un microservicio.

**Asignatura:** Desarrollo Fullstack II (DSY1104)
**Sección:** 002D

## Integrantes

| Nombre | Usuario GitHub | Rol en el equipo |
|---|---|---|
| Angela Carrasco | AngeCO25 | Líder de equipo |
| Vicente Grinen | vicentegrinen | Desarrollo |
| Benjamín Sanhueza | benjamin-sz | Desarrollo |

## Qué hace la aplicación

CompraSegura es una plataforma de compras para empresas que se abastecen de materiales
de construcción, herramientas, pinturas, materiales eléctricos y artículos de ferretería.

Esta API REST entrega los datos y las reglas de negocio que consume el frontend en React:

- Consultar el catálogo de productos y filtrarlo por categoría
- Obtener el detalle de un producto con su proveedor, precio y stock disponible
- Registrar empresas proveedoras con validación de RUT, correo, teléfono, región y comuna
- Registrar clientes compradores
- Iniciar sesión e identificar al usuario en cada petición (cabecera `X-Usuario-Id`), con permisos según su rol
- Guardar el carrito de cada usuario en la base de datos, con control de stock
- Confirmar la compra: genera el pedido, descuenta el stock y vacía el carrito
- Aprobar o rechazar las solicitudes de registro de proveedores (administrador)
- Permitir que cada proveedor gestione únicamente sus propios productos
- Exponer un **gateway** que es la única puerta de entrada: maneja el CORS y reenvía las peticiones `/api/**` al backend, que queda oculto en un puerto interno

En la Evaluación Parcial 2 el proyecto se reconstruyó con React y los datos se simulaban
con `localStorage`. En esta entrega esos datos pasan a una base de datos MySQL, expuestos
mediante una API con Spring Boot, detrás de un gateway.

## Arquitectura

El repositorio contiene dos aplicaciones Spring Boot independientes:

| Módulo | Carpeta | Descripción |
|---|---|---|
| **API CompraSegura** | `/` (raíz) | API REST principal (puerto interno **8081**): catálogo, registro, carrito, pedidos y administración. Conectada a MySQL |
| **Gateway (portal)** | `gateway/` | Puerta de entrada pública (puerto **8080**): maneja el CORS y reenvía `/api/**` al backend, ocultando su dirección y puerto |

```
                       ┌───────────────────────┐   puerto 8080    ┌───────────────────────┐   puerto 8081
Frontend React ──────▶ │ Gateway (portal)      │ ───────────────▶ │ API CompraSegura      │ ───▶ MySQL
   (solo conoce        │ CORS + enmascarado    │   (red interna)  │ (127.0.0.1, no se     │
    el gateway)        └───────────────────────┘                  │  expone al exterior)  │
                                                                  └───────────────────────┘
```

## Tecnologías

### API CompraSegura (raíz)

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje del backend |
| Spring Boot | 3.3.5 | Framework base de la API REST |
| Spring Web | Gestionada por Spring Boot | Controladores y endpoints REST |
| Spring Data JPA (Hibernate) | Gestionada por Spring Boot | Acceso a la base de datos mediante entidades y repositorios |
| spring-security-crypto | Gestionada por Spring Boot | Solo el cifrado BCrypt de contraseñas |
| springdoc-openapi (Swagger UI) | 2.6.0 | Documentación interactiva de los endpoints |
| MySQL | 8 | Base de datos relacional |
| Bean Validation | Gestionada por Spring Boot | Validación de los datos recibidos |
| Lombok | Gestionada por Spring Boot | Reducción de código repetitivo en las entidades |
| Maven | 3.9+ | Gestión de dependencias y construcción del proyecto |
| JUnit 5 y MockMvc | Gestionadas por Spring Boot | Pruebas unitarias y de integración |
| H2 | Gestionada por Spring Boot | Base de datos en memoria solo para las pruebas |

### Gateway (`gateway/`)

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 | Lenguaje del gateway |
| Spring Boot | 4.2.0 | Framework base |
| Spring WebMVC | Gestionada por Spring Boot | Controladores y filtros |
| RestClient | Incluido en Spring | Cliente HTTP hacia el microservicio |
| Maven Wrapper | Incluido (`mvnw`) | Construcción sin instalar Maven |

## Estructura del proyecto

```
EVA3_002D_ACarrasco_VGrinen_BSanhueza/
├── deploy/                          Archivos de despliegue en AWS EC2
│   ├── comprasegura.service         Servicio systemd del backend (puerto 8081)
│   └── comprasegura-gateway.service Servicio systemd del gateway (puerto 8080)
├── frontend-integracion/
│   └── api.js                       Cliente HTTP listo para usar en el frontend
├── gateway/                         Gateway / portal (Spring Boot independiente)
│   ├── src/main/java/com/comprasegura/portal/
│   │   ├── config/                  CORS (único lugar) y bean RestClient
│   │   ├── controller/              ProxyController (reenvío /api/**)
│   │   └── PortalApplication.java
│   ├── src/main/resources/
│   │   └── application.properties   Puerto, URL del backend y orígenes CORS
│   ├── src/test/                    Prueba de arranque del contexto
│   ├── mvnw / mvnw.cmd              Maven Wrapper
│   └── pom.xml
├── src/
│   ├── main/
│   │   ├── java/cl/comprasegura/api/
│   │   │   ├── config/              Configuración web, BCrypt y datos iniciales
│   │   │   ├── controller/          Endpoints REST
│   │   │   ├── dto/                 Objetos de entrada y salida de la API
│   │   │   ├── exception/           Manejo centralizado de errores
│   │   │   ├── model/               Entidades JPA
│   │   │   ├── repository/          Acceso a datos
│   │   │   ├── service/             Reglas de negocio
│   │   │   ├── web/                 Identificación del usuario (cabecera X-Usuario-Id)
│   │   │   └── validation/          Validador de RUT
│   │   └── resources/
│   │       ├── application.properties
│   │       └── regiones.json        Regiones y comunas de Chile
│   └── test/                        Pruebas automatizadas
├── .env.example                     Ejemplo de variables de entorno
├── INTEGRACION_FRONTEND.md          Guía para conectar el frontend
└── pom.xml
```

## Modelo de datos

La API usa JPA/Hibernate: las tablas se crean automáticamente en MySQL al primer arranque
a partir de las entidades del paquete `model`.

| Entidad | Descripción |
|---|---|
| `Usuario` | Cuenta de acceso: correo, nombre, contraseña cifrada (BCrypt), `Rol` y `EstadoCuenta` |
| `Rol` | `CLIENTE`, `PROVEEDOR` o `ADMIN` |
| `EstadoCuenta` | Estado de la cuenta (por ejemplo, pendiente de aprobación o aprobada) |
| `Categoria` | Categoría de productos (Construcción, Herramientas, Pinturas, Eléctricos, Ferretería) |
| `Proveedor` | Empresa proveedora identificada por su RUT y asociada a una categoría |
| `Producto` | Producto con código, nombre, categoría, proveedor, precio, stock e imagen |
| `CarritoItem` | Producto y cantidad en el carrito de un usuario, guardado en la base de datos |
| `Pedido` | Compra confirmada por un usuario |
| `PedidoItem` | Detalle (producto, cantidad y precio) de cada pedido |

## Lógica de negocio

- **Registro de proveedores:** se valida RUT (formato y dígito verificador), correo, teléfono, región y comuna. La cuenta queda pendiente hasta que el administrador la apruebe o rechace.
- **Registro de clientes:** la cuenta queda activa al instante.
- **Productos:** un proveedor solo puede crear, editar y eliminar sus propios productos; el administrador puede gestionar cualquiera.
- **Carrito:** se guarda por usuario en la base de datos y no permite superar el stock disponible.
- **Compra:** al confirmar se genera el pedido, se descuenta el stock y se vacía el carrito. Si el stock no alcanza, responde `409`.
- **Datos iniciales:** al primer arranque se cargan 5 categorías, 5 proveedores y 10 productos, y se crea el administrador (si `ADMIN_PASSWORD` está definida).

## Instalación

Requiere JDK 17 o superior (JDK 21 para el gateway), Maven 3.9+ y MySQL 8 instalado en el equipo.

```
git clone https://github.com/AngeCO25/EVA3_002D_ACarrasco_VGrinen_BSanhueza.git
cd EVA3_002D_ACarrasco_VGrinen_BSanhueza
```

Crear la base de datos y el usuario en MySQL:

```
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS comprasegura; CREATE USER IF NOT EXISTS 'comprasegura'@'localhost' IDENTIFIED BY 'comprasegura'; GRANT ALL ON comprasegura.* TO 'comprasegura'@'localhost';"
```

Configurar las variables de entorno (ver `.env.example`):

```
export DB_URL="jdbc:mysql://localhost:3306/comprasegura?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago"
export DB_USER=comprasegura
export DB_PASS=comprasegura
export ADMIN_PASSWORD='Admin1234'
```

| Variable | Obligatoria | Descripción |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASS` | Sí | Conexión a MySQL |
| `ADMIN_PASSWORD` | Recomendada | Clave del administrador inicial. Si no se define, no se crea el administrador |
| `ADMIN_EMAIL` | No | Correo del administrador. Por defecto `admin@comprasegura.cl` |
| `PORT` | No | Puerto **interno** de la API. Por defecto 8081 |
| `SERVER_ADDRESS` | No | Dirección donde escucha la API. Por defecto `127.0.0.1` (solo accesible desde la misma máquina, es decir, desde el gateway) |
| `DDL_AUTO` | No | Modo de Hibernate para las tablas. Por defecto `update` |

## Ejecución

### API CompraSegura

```
mvn spring-boot:run
```

La API queda disponible solo de forma interna en http://localhost:8081 (el frontend nunca la llama directo).

Para comprobar que funciona: http://localhost:8081/api/health (o, con el gateway arriba, http://localhost:8080/api/health)

Para generar el archivo ejecutable:

```
mvn clean package -DskipTests
java -jar target/comprasegura-api-1.0.0.jar
```

### Gateway (portal)

```
cd gateway
./mvnw spring-boot:run
```

Configuración en `gateway/src/main/resources/application.properties`:

| Propiedad | Variable de entorno | Valor por defecto | Descripción |
|---|---|---|---|
| `server.port` | `GATEWAY_PORT` | `8080` | Puerto público del gateway (el único que usa el frontend) |
| `microservicio.url` | `BACKEND_URL` | `http://127.0.0.1:8081` | Dirección interna del backend |
| `cors.allowed-origins` | `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Orígenes del frontend permitidos, separados por coma |

> **Puertos:** el gateway usa el **8080** (público) y la API el **8081** (interno), así que ya no
> chocan. Para cambiarlos: `GATEWAY_PORT` en el gateway, y `PORT` en la API junto con `BACKEND_URL`
> en el gateway. Orden de arranque: primero la API, luego el gateway.

#### Cómo funciona el gateway

| Método | Ruta | Descripción |
|---|---|---|
| `*` | `/api/**` | Reenvía la petición (método, ruta, query y cuerpo) a la API. Es la única ruta que atiende; cualquier otra devuelve 404 |
| `OPTIONS` | `/api/**` | Preflight de CORS: lo responde el gateway sin consultar a la API |

- **CORS:** se configura solo en el gateway (`CORS_ALLOWED_ORIGINS`). La API no tiene CORS.
- **Enmascarado:** el frontend solo conoce la dirección del gateway. La dirección y el puerto de la API no salen en ninguna respuesta; si la API falla o no responde, el gateway devuelve un `503` genérico.
- Solo viajan hacia la API las cabeceras `Accept`, `Content-Type` y `X-Usuario-Id`, y solo vuelven el código y el cuerpo JSON. Rutas internas como Swagger no pasan por el gateway.
- Las rutas con `..`, `;` o `//` se rechazan con `400`.

## Documentación de la API (Swagger)

Con la API en ejecución, los endpoints se pueden ver y probar desde Swagger UI (solo de forma interna, en el puerto de la API; el gateway no lo expone):

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8081/swagger-ui/index.html |
| Especificación OpenAPI (JSON) | http://localhost:8081/v3/api-docs |

Para probar las rutas que requieren sesión desde Swagger: ejecutar `POST /api/auth/login`, copiar el
`id` de la respuesta y enviarlo en la cabecera `X-Usuario-Id`.

## Roles

| Rol | Cómo se obtiene | Permisos |
|---|---|---|
| CLIENTE | `POST /api/auth/registro-cliente`, queda activo al instante | Carrito y pedidos |
| PROVEEDOR | `POST /api/auth/registro-proveedor`, queda pendiente hasta que el administrador lo apruebe | Lo del cliente, más crear, editar y eliminar sus propios productos |
| ADMIN | Se crea al iniciar la aplicación | Todo lo anterior, aprobar o rechazar proveedores y gestionar cualquier producto |

## Endpoints de la API (CRUD)

Las rutas marcadas como «Sesión» requieren la cabecera `X-Usuario-Id: <id del usuario>` (el `id` que devuelve el login). Estas rutas se llaman a través del gateway (puerto 8080).

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Valida correo y clave y entrega los datos del usuario (incluido su `id`) |
| POST | `/api/auth/registro-proveedor` | Público | Solicitud de registro de un proveedor |
| POST | `/api/auth/registro-cliente` | Público | Registro de un comprador |
| GET | `/api/auth/me` | Sesión | Datos del usuario de la sesión |
| GET | `/api/productos` | Público | Catálogo, con filtros opcionales `categoria` y `rut` |
| GET | `/api/productos/{codigo}` | Público | Detalle de un producto |
| POST | `/api/productos` | Proveedor o Admin | Crea un producto |
| PUT | `/api/productos/{codigo}` | Dueño o Admin | Edita un producto |
| DELETE | `/api/productos/{codigo}` | Dueño o Admin | Elimina un producto |
| GET | `/api/categorias` | Público | Lista de categorías |
| GET | `/api/proveedores` | Público | Lista de proveedores aprobados |
| GET | `/api/regiones` | Público | Regiones y comunas |
| GET | `/api/carrito` | Sesión | Carrito del usuario con cantidades y total |
| POST | `/api/carrito/items` | Sesión | Agrega una unidad de un producto |
| PUT | `/api/carrito/items/{codigo}` | Sesión | Modifica la cantidad |
| DELETE | `/api/carrito/items/{codigo}` | Sesión | Quita un producto del carrito |
| DELETE | `/api/carrito` | Sesión | Vacía el carrito |
| POST | `/api/pedidos` | Sesión | Confirma la compra y descuenta el stock |
| GET | `/api/pedidos` | Sesión | Historial de pedidos del usuario |
| GET | `/api/pedidos/{id}` | Sesión | Detalle de un pedido propio |
| GET | `/api/admin/cuentas` | Admin | Solicitudes de proveedores, filtrables por `estado` |
| PUT | `/api/admin/cuentas/{id}/aprobar` | Admin | Aprueba un proveedor |
| PUT | `/api/admin/cuentas/{id}/rechazar` | Admin | Rechaza un proveedor |
| GET | `/api/health` | Público | Estado del servicio |

Todos los errores responden con el mismo formato:

```json
{ "status": 400, "mensaje": "Hay campos con datos invalidos.", "errores": { "rut": "..." }, "timestamp": "..." }
```

| Código | Significado |
|---|---|
| 400 | Datos inválidos |
| 401 | Sin sesión (falta `X-Usuario-Id` o el usuario no existe) o credenciales incorrectas |
| 403 | Sin permisos o cuenta pendiente de aprobación |
| 404 | Recurso inexistente |
| 409 | Registro duplicado o stock insuficiente |

## Integración con el frontend

El frontend en React consume la API por HTTP/JSON. Los nombres de campo (`codigo`, `nombre`,
`categoria`, `precio`, `stock`, `rut`, `imagen`) se mantuvieron respecto a la Evaluación 2, por lo
que los componentes casi no cambian: lo que cambia es de dónde salen los datos.

**Flujo de datos:**

1. El frontend llama al gateway mediante `frontend-integracion/api.js`, que agrega la cabecera `X-Usuario-Id` en cada petición y maneja los errores.
2. En desarrollo, Vite redirige `/api` hacia el gateway (`http://localhost:8080`); en producción el frontend se construye con `VITE_API_URL` apuntando al gateway. El gateway maneja el CORS y reenvía a la API.
3. La API identifica al usuario, aplica las reglas de negocio, consulta MySQL y responde en JSON.
4. Si la sesión falta o ya no es válida (`401`), el frontend la descarta y lleva al usuario al login.

El detalle paso a paso (qué función reemplaza a cuál) está en `INTEGRACION_FRONTEND.md`.

## Identificación del usuario (sin JWT)

El proyecto no usa JWT ni Spring Security:

1. El usuario inicia sesión en `POST /api/auth/login` con su correo y contraseña. La API verifica la contraseña (guardada con BCrypt) y devuelve los datos del usuario, incluido su `id`.
2. El frontend guarda esos datos y envía el `id` en la cabecera `X-Usuario-Id` en cada petición.
3. La API busca al usuario en la base de datos en cada petición y exige que su cuenta esté aprobada; una cuenta rechazada pierde el acceso de inmediato.
4. Los permisos por rol (cliente, proveedor, administrador) se verifican en los controladores y servicios.

> **Importante:** como no hay token firmado, la cabecera `X-Usuario-Id` no es una prueba de identidad:
> cualquiera que pueda llamar al gateway y conozca el `id` de otro usuario podría actuar como él. Es
> aceptable para un proyecto académico o de demostración, pero antes de usarlo con usuarios reales
> hay que volver a agregar algún mecanismo de autenticación (tokens, sesión con cookie, etc.). Por eso
> la API escucha solo en `127.0.0.1`: la única forma de llegar a ella debe ser pasando por el gateway.

## Módulos y responsables

| Módulo | Paquetes y archivos principales | A cargo de |
|---|---|---|
| Catálogo y productos | `ProductoController`, `ProductoService`, `CatalogoController`, `Producto`, `Categoria` | _Completar_ |
| Autenticación y registro de proveedores | `AuthController`, `AuthService`, `UsuarioActualResolver`, `RutUtil` | _Completar_ |
| Carrito, pedidos y administración | `CarritoService`, `PedidoService`, `CuentaAdminService` | _Completar_ |
| Gateway / portal | `gateway/`: `ProxyController`, `ConfiguracionWeb` (CORS) | _Completar_ |

## Pruebas automatizadas

Ejecutar todas las pruebas de la API (usan H2 en memoria, no requieren MySQL):

```
mvn test
```

| Archivo de prueba | Elemento verificado | Casos |
|---|---|---|
| `RutUtilTest` | Validación del RUT: formato, largo y dígito verificador | 5 |
| `FlujoCompletoTest` | Catálogo público, rutas que exigen sesión, registro y aprobación de proveedores, permisos por rol, validación de datos, carrito, compra y descuento de stock | 7 |
| **Total API** | **2 archivos** | **12** |

Gateway:

```
cd gateway
./mvnw test
```

| Archivo de prueba | Elemento verificado | Casos |
|---|---|---|
| `PortalApplicationTests` | Que el contexto de Spring del gateway arranque correctamente | 1 |

## Despliegue en AWS EC2

```
Navegador ─▶ Gateway :8080 ─▶ Backend :8081 (jar) ─▶ RDS MySQL
```

- El grupo de seguridad del gateway abre el puerto 8080 al público (es la única puerta de entrada).
- El del backend abre el puerto 8081 solo al grupo de seguridad del gateway (si ambos van en la misma EC2, no se abre al exterior y la API escucha en `127.0.0.1`; si van en máquinas distintas, defina `SERVER_ADDRESS=0.0.0.0` en el backend).
- El de la base de datos abre el puerto 3306 solo al grupo de seguridad del backend.

Pasos resumidos en el backend (Amazon Linux 2023):

```
sudo dnf install -y java-17-amazon-corretto-headless
sudo mkdir -p /opt/comprasegura
sudo cp comprasegura-api.jar /opt/comprasegura/
sudo cp deploy/comprasegura.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now comprasegura
```

Las variables de entorno del backend se definen en `/etc/comprasegura.env`. El gateway se instala igual, con
`deploy/comprasegura-gateway.service` y sus variables (`BACKEND_URL`, `CORS_ALLOWED_ORIGINS`) en
`/etc/comprasegura-gateway.env`. El frontend se construye con `VITE_API_URL` apuntando al gateway y su
origen se agrega a `CORS_ALLOWED_ORIGINS`.

## Documentación del proyecto

| Documento | Contenido |
|---|---|
| `INTEGRACION_FRONTEND.md` | Cómo conectar el frontend React con el gateway y qué función reemplaza a cuál |
| `.env.example` | Variables de entorno necesarias |
| `deploy/` | Servicios systemd del backend y del gateway para EC2 |
| `frontend-integracion/api.js` | Cliente HTTP del frontend (maneja la sesión y los errores) |
| `gateway/` | Código y configuración del gateway / portal |
