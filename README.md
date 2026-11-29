# Arácnido Store

Proyecto de e-commerce con temática del universo arácnido, hecho en el curso de Back-End Java. El repositorio tiene tres carpetas:

| Carpeta | Qué contiene | Tecnología |
|---|---|---|
| [`preentrega/`](./preentrega) | Preentrega: sistema de productos y pedidos por consola | Java puro |
| [`api/`](./api) | Entrega final: API REST del e-commerce | Spring Boot y MySQL |
| [`frontend/`](./frontend) | Página web que usa la API: catálogo, carrito, pedidos y administración | HTML, CSS y JavaScript |

## Qué hace la API

Gestiona productos, categorías, usuarios y pedidos. Incluye validaciones, manejo de errores, control de stock, estados de pedido, historial por usuario y login con JWT con dos roles (`USER` y `ADMIN`).

## Cómo ejecutarlo

Necesitás JDK 21, Maven y MySQL corriendo en `localhost:3306`.

1. Entrá a la carpeta `api` y copiá el archivo de configuración local:

   ```
   cd api
   cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
   ```

   En PowerShell: `Copy-Item src\main\resources\application-local.properties.example src\main\resources\application-local.properties`

2. Abrí `application-local.properties` y escribí la contraseña de tu MySQL.
3. Levantá la API:

   ```
   mvn spring-boot:run
   ```

   La base `aracnido_store`, las tablas y los datos de ejemplo se crean solos. La API queda en http://localhost:8080.

4. Abrí la carpeta `frontend/` en VS Code, hacé clic derecho en `index.html` y elegí "Open with Live Server". No lo abras con doble clic: el navegador bloquea las llamadas a la API.

## Usuarios de prueba

Se crean solos al arrancar:

| Rol | Email | Contraseña | Qué puede hacer |
|---|---|---|---|
| ADMIN | `admin@aracnido.com` | `admin1234` | Todo: gestionar productos, categorías y usuarios, ver todos los pedidos y cambiar su estado |
| USER | `peter@dailybugle.com` | `peter1234` | Ver el catálogo, comprar y ver sus propios pedidos |

Cualquier persona puede crear una cuenta nueva desde "Crear cuenta" (siempre con rol USER).

## Endpoints principales

Acceso: **Público** (sin login), **Sesión** (hay que iniciar sesión) o **Admin** (solo administrador).

| Recurso | Endpoints |
|---|---|
| Autenticación | Público: `POST /api/auth/register`, `POST /api/auth/login`. Sesión: `GET /api/auth/me` |
| Productos | Público: `GET /api/productos`, `GET /api/productos/{id}`. Admin: `POST`, `PUT` y `DELETE` |
| Categorías | Público: `GET /api/categorias`, `GET /api/categorias/{id}`. Admin: `POST`, `PUT` y `DELETE` |
| Usuarios | Admin: listar, ver, editar y eliminar. Sesión: `GET /api/usuarios/{id}/pedidos` (un USER solo ve el suyo) |
| Pedidos | Sesión: `POST /api/pedidos`, `GET /api/pedidos/{id}` (un USER solo ve los suyos). Admin: `GET /api/pedidos`, `PATCH /api/pedidos/{id}/estado` |

Más detalle en [`api/README.md`](./api/README.md). La carpeta [`api/requests/`](./api/requests) tiene peticiones de ejemplo para probar cada endpoint con la extensión REST Client de VS Code.

## Autora

Katherine Cobos
