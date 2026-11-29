# Arácnido Store - API REST

API REST del e-commerce Arácnido Store, hecha con Spring Boot y MySQL para la entrega final del curso de Back-End Java. Gestiona productos, categorías, usuarios y pedidos, con control de stock, estados de pedido, historial por usuario y login con JWT (roles USER y ADMIN).

## Tecnologías

- Java 21
- Spring Boot 3.3.4 (Web, Data JPA, Validation y Security)
- JWT (JJWT 0.13.0) y contraseñas con BCrypt
- MySQL 8
- Maven
- JUnit 5 y Mockito para los tests

## Requisitos

- JDK 21 o superior
- MySQL corriendo en `localhost:3306`
- Maven (o la extensión "Extension Pack for Java" de VS Code, que lo incluye)
- Para probar los endpoints: la extensión REST Client de VS Code

## Cómo ejecutarlo

**1. Clonar el repositorio**

```
git clone https://github.com/kbcobos/aracnido-store.git
cd aracnido-store/api
```

**2. Configurar la contraseña de MySQL**

La contraseña real no está en el repositorio: va en un archivo local que Git ignora. Copiá el archivo de ejemplo:

```
cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
```

En PowerShell: `Copy-Item src\main\resources\application-local.properties.example src\main\resources\application-local.properties`

Abrí `application-local.properties` y reemplazá `TU_CONTRASEÑA_DE_MYSQL` por tu contraseña. Si tu usuario de MySQL no es `root`, cambialo en `application.properties` (`spring.datasource.username`).

**3. No hace falta crear la base**

La API crea la base `aracnido_store` y las tablas sola. La primera vez que arranca carga datos de ejemplo (3 categorías y 5 productos) y crea dos usuarios de prueba.

**4. Levantar la API**

```
mvn spring-boot:run
```

También se puede abrir `AracnidoStoreApiApplication.java` en VS Code y apretar Run sobre el método `main`. Cuando aparece `Started AracnidoStoreApiApplication`, la API está en http://localhost:8080. Para probarla, abrí http://localhost:8080/api/productos en el navegador.

**5. Probar los endpoints**

En la carpeta [`requests/`](./requests) hay archivos `.http` con un ejemplo para cada endpoint. Cada archivo tiene arriba un bloque de login que guarda el token: ejecutalo primero. Las peticiones se envían con el enlace "Send Request" que aparece sobre cada una.

**6. Correr los tests**

Son 63 tests y no necesitan MySQL. Hay tests de la lógica (services, estados de pedido y JWT) y tests de los controladores (rutas, códigos de respuesta, validaciones y permisos), que simulan peticiones HTTP con `MockMvc`:

```
mvn test
```

## Login y roles

La API usa JWT, sin sesiones en el servidor.

1. `POST /api/auth/register` o `POST /api/auth/login` devuelven un token.
2. En cada petición protegida se envía el encabezado `Authorization: Bearer <token>`.
3. El token dura 1 hora (se configura con `jwt.expiration`, en milisegundos).

| Rol | Cómo se obtiene | Qué puede hacer |
|---|---|---|
| USER | Registrándose en `/api/auth/register` | Ver el catálogo, crear pedidos y ver solo sus pedidos |
| ADMIN | Lo crea la API al arrancar | Lo mismo que USER, más gestionar productos, categorías y usuarios, ver todos los pedidos y cambiar su estado |

Usuarios de prueba (solo para desarrollo, se configuran en `application.properties`):

| Rol | Email | Contraseña |
|---|---|---|
| ADMIN | `admin@aracnido.com` | `admin1234` |
| USER | `peter@dailybugle.com` | `peter1234` |

Ejemplo de registro (`POST /api/auth/register`). El login solo necesita `email` y `password`:

```json
{ "nombre": "Miles Morales", "email": "miles@mail.com", "password": "spidey123" }
```

Respuesta:

```json
{ "token": "eyJhbGciOi...", "id": 3, "nombre": "Miles Morales", "email": "miles@mail.com", "rol": "USER" }
```

Medidas de seguridad:

- Las contraseñas se guardan con BCrypt y nunca se devuelven.
- La clave `jwt.secret` (mínimo 32 caracteres) tiene un valor de desarrollo en `application.properties`. En un despliegue real hay que reemplazarla desde `application-local.properties` o una variable de entorno.
- Si el login falla, el mensaje es el mismo para email inexistente y contraseña incorrecta.
- Un USER no puede ver pedidos de otros ni crear pedidos a nombre de otro usuario (error 403).

## Endpoints

Base: `http://localhost:8080/api`

Acceso: **Público** (sin login), **Sesión** (hay que iniciar sesión) o **Admin** (solo administrador). Sin token en una ruta protegida la respuesta es 401. Con token pero sin permiso, 403.

### Autenticación

| Acceso | Método | Ruta | Descripción | Respuestas |
|---|---|---|---|---|
| Público | POST | `/auth/register` | Crea una cuenta USER y devuelve el token | 201, 400, 409 |
| Público | POST | `/auth/login` | Inicia sesión y devuelve el token | 200, 400, 401 |
| Sesión | GET | `/auth/me` | Datos del usuario del token | 200, 401 |

### Productos

| Acceso | Método | Ruta | Descripción | Respuestas |
|---|---|---|---|---|
| Público | GET | `/productos` | Lista todos los productos | 200 |
| Público | GET | `/productos?nombre=traje` | Busca por nombre (parcial, sin distinguir mayúsculas) | 200 |
| Público | GET | `/productos?min=5000&max=40000` | Filtra por rango de precio | 200, 400 |
| Público | GET | `/productos?orden=precio` | Ordena por precio, de mayor a menor | 200, 400 |
| Público | GET | `/productos/{id}` | Detalle de un producto | 200, 404 |
| Público | GET | `/productos/stock-bajo` | Productos con menos de 5 unidades (`?limite=10` cambia el límite) | 200 |
| Público | GET | `/productos/categoria/{nombre}` | Productos de una categoría, por nombre | 200 |
| Público | GET | `/productos/valor-inventario` | Suma de precio por stock de todo el inventario | 200 |
| Público | GET | `/productos/con-categoria` | Lista con el nombre de la categoría de cada producto | 200 |
| Admin | POST | `/productos` | Crea un producto | 201, 400, 404, 409 |
| Admin | PUT | `/productos/{id}` | Actualiza un producto | 200, 400, 404, 409 |
| Admin | DELETE | `/productos/{id}` | Elimina un producto | 204, 404, 409 |

### Categorías

| Acceso | Método | Ruta | Descripción | Respuestas |
|---|---|---|---|---|
| Público | GET | `/categorias` | Lista las categorías | 200 |
| Público | GET | `/categorias/{id}` | Detalle de una categoría | 200, 404 |
| Público | GET | `/categorias/{id}/productos` | Productos de una categoría, por id | 200, 404 |
| Admin | POST | `/categorias` | Crea una categoría | 201, 400, 409 |
| Admin | PUT | `/categorias/{id}` | Actualiza una categoría | 200, 400, 404, 409 |
| Admin | DELETE | `/categorias/{id}` | Elimina una categoría (409 si tiene productos) | 204, 404, 409 |

### Usuarios

El alta de usuarios se hace con `POST /api/auth/register`.

| Acceso | Método | Ruta | Descripción | Respuestas |
|---|---|---|---|---|
| Admin | GET | `/usuarios` | Lista los usuarios | 200 |
| Admin | GET | `/usuarios/{id}` | Detalle de un usuario | 200, 404 |
| Admin | PUT | `/usuarios/{id}` | Actualiza un usuario | 200, 400, 404, 409 |
| Admin | DELETE | `/usuarios/{id}` | Elimina un usuario (409 si tiene pedidos) | 204, 404, 409 |
| Sesión | GET | `/usuarios/{id}/pedidos` | Historial de pedidos del usuario (un USER solo ve el suyo) | 200, 403, 404 |

### Pedidos

| Acceso | Método | Ruta | Descripción | Respuestas |
|---|---|---|---|---|
| Sesión | POST | `/pedidos` | Crea un pedido del usuario del token. Valida y descuenta el stock; queda PENDIENTE | 201, 400, 403, 404 |
| Admin | GET | `/pedidos` | Lista todos los pedidos (los más nuevos primero) | 200 |
| Sesión | GET | `/pedidos/{id}` | Detalle de un pedido (un USER solo ve los suyos) | 200, 403, 404 |
| Admin | PATCH | `/pedidos/{id}/estado` | Cambia el estado del pedido | 200, 400, 404, 409 |

## Formato de las peticiones

Crear o actualizar un producto (`POST` o `PUT /api/productos`):

```json
{
  "nombre": "Guantes Arácnidos",
  "descripcion": "Guantes con agarre adhesivo",
  "precio": 15000.00,
  "stock": 10,
  "imagenUrl": "img/guantes.jpg",
  "categoriaId": 2
}
```

`imagenUrl` puede ser una ruta de la carpeta `frontend/img/` (por ejemplo `img/guantes.jpg`) o una URL completa.

Crear un pedido (`POST /api/pedidos`). El pedido es del usuario del token. El campo `usuarioId` es opcional y solo un ADMIN puede indicar otro usuario:

```json
{
  "itemsPedido": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 2, "cantidad": 1 }
  ]
}
```

Cambiar el estado (`PATCH /api/pedidos/{id}/estado`):

```json
{ "estado": "CONFIRMADO" }
```

Respuesta de un pedido:

```json
{
  "id": 1,
  "usuarioId": 1,
  "usuarioNombre": "Peter B. Parker",
  "fecha": "2026-11-06T10:35:48.028444",
  "estado": "PENDIENTE",
  "total": 179000.00,
  "items": [
    { "productoId": 1, "productoNombre": "Lanzarredes Mecánico",
      "cantidad": 2, "precioUnitario": 45000.00, "subtotal": 90000.00 },
    { "productoId": 2, "productoNombre": "Traje Arácnido Clásico",
      "cantidad": 1, "precioUnitario": 89000.00, "subtotal": 89000.00 }
  ]
}
```

## Reglas de negocio

- **Stock:** al crear un pedido se controla que haya stock de cada producto. Si falta, responde 400 y no se descuenta nada: el pedido se guarda completo o no se guarda.
- **Precio del pedido:** cada línea guarda el precio que tenía el producto al comprar. Si el precio cambia después, los pedidos anteriores no se modifican.
- **Estados del pedido:** un pedido empieza PENDIENTE, pasa a CONFIRMADO, luego a ENVIADO y por último a ENTREGADO. Se puede pasar a CANCELADO solo desde PENDIENTE o CONFIRMADO. Un cambio no permitido responde 409. Al cancelar, el stock se devuelve.
- **Alertas de stock:** `GET /api/productos/stock-bajo` lista los productos con menos de 5 unidades (se cambia con `aracnido.stock.minimo`). Al crear un pedido, si un producto queda por debajo del mínimo, se muestra un aviso en la consola de la API.
- **Nombres únicos:** no puede haber dos productos ni dos categorías con el mismo nombre, ni dos usuarios con el mismo email (sin distinguir mayúsculas). Responde 409.
- **Dinero:** los precios usan `BigDecimal` (`DECIMAL(10,2)` en MySQL) para evitar errores de redondeo.

## Errores

Todos los errores tienen el mismo formato (lo arma `GlobalExceptionHandler`):

```json
{
  "timestamp": "2026-11-06T10:40:12.123",
  "status": 404,
  "error": "Not Found",
  "mensaje": "No existe un producto con ID 99"
}
```

Si fallan las validaciones, se agrega el detalle por campo:

```json
{
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay datos inválidos en la solicitud",
  "errores": {
    "nombre": "El nombre es obligatorio",
    "precio": "El precio debe ser mayor a 0"
  }
}
```

| Código | Cuándo |
|---|---|
| 200, 201, 204 | Todo bien, recurso creado o eliminado |
| 400 | Datos inválidos, JSON mal formado, stock insuficiente o parámetro inválido |
| 401 | Falta el token, es inválido o venció; o email o contraseña incorrectos en el login |
| 403 | Hay sesión pero no hay permiso (ruta de Admin, o pedido de otro usuario) |
| 404 | El producto, categoría, usuario o pedido no existe |
| 405 | Método HTTP no permitido en esa ruta |
| 409 | Nombre o email repetido, cambio de estado no permitido, o recurso en uso (por ejemplo, una categoría con productos) |

## Organización del código

El código está en `src/main/java/com/aracnidostore/`, dividido en carpetas por función:

- `controller`: reciben las peticiones HTTP.
- `service`: contienen la lógica de negocio.
- `repository`: acceden a MySQL con Spring Data JPA.
- `model`: entidades de la base de datos.
- `dto`: los JSON de entrada y salida.
- `exception`: excepciones propias y `GlobalExceptionHandler`.
- `security`: JWT, filtro de autenticación y errores 401 y 403.
- `config`: CORS, seguridad y carga de datos de ejemplo.

Otros archivos importantes:

- `src/main/resources/application.properties`: configuración.
- `src/test/`: tests unitarios y tests de controladores (`controller/`).
- `requests/`: peticiones de ejemplo.

Una petición recorre: controller, service, repository y MySQL. Los controladores devuelven DTOs y no las entidades directamente.

Tablas: `categorias` tiene muchos `productos`. `usuarios` (con contraseña encriptada y rol) tiene muchos `pedidos`, y cada pedido tiene `lineas_pedido` que apuntan a `productos`.

## CORS

La API acepta peticiones del navegador desde los orígenes de `aracnido.cors.origins` (en `application.properties`). Por defecto son `localhost:5500` (Live Server), `3000` y `5173`. Si el frontend se publica en otro dominio, hay que agregarlo a esa lista.

## Autora

Katherine Cobos
