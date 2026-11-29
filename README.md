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
- Iniciar sesión y proteger las rutas con JWT según el rol del usuario
- Guardar el carrito de cada usuario en la base de datos, con control de stock
- Confirmar la compra: genera el pedido, descuenta el stock y vacía el carrito
- Aprobar o rechazar las solicitudes de registro de proveedores (administrador)
- Permitir que cada proveedor gestione únicamente sus propios productos
- Exponer un **gateway** que valida el token JWT y reenvía las peticiones `/api/**` a un microservicio

En la Evaluación Parcial 2 el proyecto se reconstruyó con React y los datos se simulaban
con `localStorage`. En esta entrega esos datos pasan a una base de datos MySQL, expuestos
mediante una API con Spring Boot y autenticación JWT.

## Arquitectura

El repositorio contiene dos aplicaciones Spring Boot independientes:

| Módulo | Carpeta | Descripción |
|---|---|---|
| **API CompraSegura** | `/` (raíz) | API REST principal: catálogo, registro, JWT, carrito, pedidos y administración. Conectada a MySQL |
| **Gateway (portal)** | `gateway/` | Puerta de entrada: emite el JWT al iniciar sesión, lo valida en cada petición a `/api/**` y reenvía la llamada al microservicio configurado |

```
                        ┌──────────────────────────────┐
Frontend React ───────▶ │  Gateway (portal) – JWT      │ ───▶ Microservicio (microservicio.url)
                        └──────────────────────────────┘

Frontend React ───────▶ API CompraSegura (Spring Boot) ───▶ MySQL
```

## Tecnologías

### API CompraSegura (raíz)

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje del backend |
| Spring Boot | 3.3.5 | Framework base de la API REST |
| Spring Web | Gestionada por Spring Boot | Controladores y endpoints REST |
| Spring Data JPA (Hibernate) | Gestionada por Spring Boot | Acceso a la base de datos mediante entidades y repositorios |
| Spring Security | Gestionada por Spring Boot | Control de acceso por rol y rutas protegidas |
| JJWT | 0.12.6 | Generación y validación de tokens JWT |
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
| JJWT (api, impl, gson) | 0.12.6 | Generación y validación de tokens JWT |
| Maven Wrapper | Incluido (`mvnw`) | Construcción sin instalar Maven |

## Estructura del proyecto

```
EVA3_002D_ACarrasco_VGrinen_BSanhueza/
├── deploy/                          Archivos de despliegue en AWS EC2
│   ├── comprasegura.service         Servicio systemd del backend
│   └── nginx-frontend.conf          Nginx del frontend con proxy hacia /api
├── frontend-integracion/
│   └── api.js                       Cliente HTTP listo para usar en el frontend
├── gateway/                         Gateway / portal (Spring Boot independiente)
│   ├── src/main/java/com/comprasegura/portal/
│   │   ├── config/                  CORS y bean RestClient
│   │   ├── controller/              AuthController (login) y ProxyController (reenvío /api/**)
│   │   ├── security/                JwtUtil (emite/valida tokens) y JwtFilter
│   │   └── PortalApplication.java
│   ├── src/main/resources/
│   │   └── application.properties   Puerto, URL del microservicio y configuración JWT
│   ├── src/test/                    Prueba de arranque del contexto
│   ├── mvnw / mvnw.cmd              Maven Wrapper
│   └── pom.xml
├── src/
│   ├── main/
│   │   ├── java/cl/comprasegura/api/
│   │   │   ├── config/              Seguridad, CORS, propiedades JWT y datos iniciales
│   │   │   ├── controller/          Endpoints REST
│   │   │   ├── dto/                 Objetos de entrada y salida de la API
│   │   │   ├── exception/           Manejo centralizado de errores
│   │   │   ├── model/               Entidades JPA
│   │   │   ├── repository/          Acceso a datos
│   │   │   ├── security/            Filtro y servicio JWT
│   │   │   ├── service/             Reglas de negocio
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
export JWT_SECRET="$(openssl rand -base64 48)"
export ADMIN_PASSWORD='Admin1234'
```

| Variable | Obligatoria | Descripción |
|---|---|---|
| `JWT_SECRET` | Sí | Clave de firma de los tokens, en Base64 y de al menos 32 bytes. Sin ella la aplicación no inicia |
| `DB_URL`, `DB_USER`, `DB_PASS` | Sí | Conexión a MySQL |
| `ADMIN_PASSWORD` | Recomendada | Clave del administrador inicial. Si no se define, no se crea el administrador |
| `ADMIN_EMAIL` | No | Correo del administrador. Por defecto `admin@comprasegura.cl` |
| `JWT_EXPIRATION_MINUTES` | No | Duración del token. Por defecto 120 |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes permitidos del frontend, separados por coma |
| `PORT` | No | Puerto de la API. Por defecto 8080 |
| `DDL_AUTO` | No | Modo de Hibernate para las tablas. Por defecto `update` |

## Ejecución

### API CompraSegura

```
mvn spring-boot:run
```

La API queda disponible en http://localhost:8080

Para comprobar que funciona: http://localhost:8080/api/health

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

| Propiedad | Valor por defecto | Descripción |
|---|---|---|
| `server.port` | `8080` | Puerto del gateway |
| `microservicio.url` | `http://localhost:8081` | Dirección del microservicio al que se reenvían las peticiones |
| `jwt.secreto` | _(definido en el archivo)_ | Clave con la que el gateway firma y valida sus tokens |
| `jwt.duracion` | `3600000` | Duración del token en milisegundos (1 hora) |

> **Importante:** tanto la API como el gateway usan por defecto el puerto 8080. Para ejecutarlos
> al mismo tiempo, cambia el puerto de uno de ellos (por ejemplo, la API con `PORT=8082`).

#### Cómo funciona el gateway

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/auth/login` | Público | Consulta las credenciales en el microservicio (`/api/v1/usuarios/login`) y, si son válidas, entrega un token JWT con el correo y el perfil |
| `*` | `/api/**` | Token | Valida el JWT y reenvía la petición (método, ruta, query y cuerpo) al microservicio |

- Si falta el token o es inválido o vencido, responde `401`.
- Si las credenciales son incorrectas, responde `401`.
- Si el microservicio no responde, el gateway devuelve `503`.
- Las peticiones `OPTIONS` (CORS) no exigen token.

## Documentación de la API (Swagger)

Con la API en ejecución, los endpoints se pueden ver y probar desde Swagger UI:

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Especificación OpenAPI (JSON) | http://localhost:8080/v3/api-docs |

Para probar las rutas protegidas desde Swagger: ejecutar `POST /api/auth/login`, copiar el
`token` de la respuesta, pulsar **Authorize** y pegarlo.

## Roles

| Rol | Cómo se obtiene | Permisos |
|---|---|---|
| CLIENTE | `POST /api/auth/registro-cliente`, queda activo al instante | Carrito y pedidos |
| PROVEEDOR | `POST /api/auth/registro-proveedor`, queda pendiente hasta que el administrador lo apruebe | Lo del cliente, más crear, editar y eliminar sus propios productos |
| ADMIN | Se crea al iniciar la aplicación | Todo lo anterior, aprobar o rechazar proveedores y gestionar cualquier producto |

## Endpoints de la API (CRUD)

Las rutas protegidas requieren la cabecera `Authorization: Bearer <token>`.

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Inicia sesión y entrega el token JWT |
| POST | `/api/auth/registro-proveedor` | Público | Solicitud de registro de un proveedor |
| POST | `/api/auth/registro-cliente` | Público | Registro de un comprador |
| GET | `/api/auth/me` | Token | Datos del usuario autenticado |
| GET | `/api/productos` | Público | Catálogo, con filtros opcionales `categoria` y `rut` |
| GET | `/api/productos/{codigo}` | Público | Detalle de un producto |
| POST | `/api/productos` | Proveedor o Admin | Crea un producto |
| PUT | `/api/productos/{codigo}` | Dueño o Admin | Edita un producto |
| DELETE | `/api/productos/{codigo}` | Dueño o Admin | Elimina un producto |
| GET | `/api/categorias` | Público | Lista de categorías |
| GET | `/api/proveedores` | Público | Lista de proveedores aprobados |
| GET | `/api/regiones` | Público | Regiones y comunas |
| GET | `/api/carrito` | Token | Carrito del usuario con cantidades y total |
| POST | `/api/carrito/items` | Token | Agrega una unidad de un producto |
| PUT | `/api/carrito/items/{codigo}` | Token | Modifica la cantidad |
| DELETE | `/api/carrito/items/{codigo}` | Token | Quita un producto del carrito |
| DELETE | `/api/carrito` | Token | Vacía el carrito |
| POST | `/api/pedidos` | Token | Confirma la compra y descuenta el stock |
| GET | `/api/pedidos` | Token | Historial de pedidos del usuario |
| GET | `/api/pedidos/{id}` | Token | Detalle de un pedido propio |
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
| 401 | Sin sesión o token inválido |
| 403 | Sin permisos o cuenta pendiente de aprobación |
| 404 | Recurso inexistente |
| 409 | Registro duplicado o stock insuficiente |

## Integración con el frontend

El frontend en React consume la API por HTTP/JSON. Los nombres de campo (`codigo`, `nombre`,
`categoria`, `precio`, `stock`, `rut`, `imagen`) se mantuvieron respecto a la Evaluación 2, por lo
que los componentes casi no cambian: lo que cambia es de dónde salen los datos.

**Flujo de datos:**

1. El frontend llama a la API mediante `frontend-integracion/api.js`, que agrega el token en cada petición y maneja los errores.
2. En desarrollo, Vite redirige `/api` hacia `http://localhost:8080`; en producción lo hace Nginx. Así el navegador habla con un solo origen y no hay problemas de CORS.
3. La API valida el token, aplica las reglas de negocio, consulta MySQL y responde en JSON.
4. Si el token falta o venció (`401`), el frontend descarta la sesión y lleva al usuario al login.

El detalle paso a paso (qué función reemplaza a cuál) está en `INTEGRACION_FRONTEND.md`.

## Autenticación con JWT

### En la API CompraSegura

1. El usuario inicia sesión en `POST /api/auth/login` con su correo y contraseña.
2. El backend verifica la contraseña (guardada con BCrypt) y devuelve un token firmado con el id y el rol.
3. El frontend envía el token en cada petición dentro de la cabecera `Authorization`.
4. Un filtro valida la firma y la expiración, y vuelve a consultar el usuario en la base de datos, de modo que una cuenta rechazada pierde el acceso de inmediato.
5. La configuración de seguridad define qué rutas son públicas y cuáles exigen un rol determinado.
6. La API es *stateless* (sin sesiones ni cookies), por lo que CSRF está deshabilitado y CORS solo permite los orígenes configurados.

### En el gateway

1. El usuario inicia sesión en `POST /auth/login` del gateway.
2. El gateway valida las credenciales contra el microservicio y genera un JWT (HS256) con el correo como `subject` y el `perfil` como claim.
3. `JwtFilter` revisa la cabecera `Authorization: Bearer <token>` en toda ruta `/api/**` antes de reenviarla.

## Módulos y responsables

| Módulo | Paquetes y archivos principales | A cargo de |
|---|---|---|
| Catálogo y productos | `ProductoController`, `ProductoService`, `CatalogoController`, `Producto`, `Categoria` | _Completar_ |
| Autenticación, JWT y registro de proveedores | `AuthController`, `AuthService`, `JwtService`, `SecurityConfig`, `RutUtil` | _Completar_ |
| Carrito, pedidos y administración | `CarritoService`, `PedidoService`, `CuentaAdminService` | _Completar_ |
| Gateway / portal | `gateway/`: `AuthController`, `ProxyController`, `JwtFilter`, `JwtUtil`, `ConfiguracionWeb` | _Completar_ |

## Pruebas automatizadas

Ejecutar todas las pruebas de la API (usan H2 en memoria, no requieren MySQL):

```
mvn test
```

| Archivo de prueba | Elemento verificado | Casos |
|---|---|---|
| `RutUtilTest` | Validación del RUT: formato, largo y dígito verificador | 5 |
| `FlujoCompletoTest` | Catálogo público, rutas protegidas, registro y aprobación de proveedores, permisos por rol, validación de datos, carrito, compra y descuento de stock | 7 |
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
Internet ─▶ EC2 frontend (Nginx: archivos estáticos y proxy /api) ─▶ EC2 backend (jar) ─▶ RDS MySQL
```

- El grupo de seguridad del frontend abre los puertos 80 y 443 al público.
- El del backend abre el puerto 8080 solo al grupo de seguridad del frontend.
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

Las variables de entorno se definen en `/etc/comprasegura.env`. El frontend se publica
con Nginx usando `deploy/nginx-frontend.conf`, que reenvía `/api` al backend.

## Documentación del proyecto

| Documento | Contenido |
|---|---|
| `INTEGRACION_FRONTEND.md` | Cómo conectar el frontend React con esta API y qué función reemplaza a cuál |
| `.env.example` | Variables de entorno necesarias |
| `deploy/` | Servicio systemd y configuración de Nginx para EC2 |
| `frontend-integracion/api.js` | Cliente HTTP del frontend (maneja el token y los errores) |
| `gateway/` | Código y configuración del gateway / portal |
