# Frontend - Arácnido Store

Página web hecha con HTML, CSS y JavaScript, sin herramientas de compilación. Se conecta a la API en `http://localhost:8080/api`.

## Cómo abrirlo

1. Levantá la API (carpeta `api/`).
2. En VS Code, hacé clic derecho en `index.html` y elegí "Open with Live Server" (puerto 5500, ya permitido por la API).

No abras los archivos `.html` con doble clic: el navegador bloquea las llamadas a la API.

## Páginas

| Página | Quién la usa | Qué hace |
|---|---|---|
| `index.html` | Todos | Inicio con categorías y productos para empezar |
| `productos.html` | Todos (el ADMIN además crea, edita y elimina) | Catálogo con búsqueda, filtro por categoría y botón "Agregar al carrito" |
| `carrito.html` | Todos (para confirmar hay que iniciar sesión) | Cantidades, total y confirmación del pedido |
| `pedidos.html` | Con sesión iniciada | USER: su historial. ADMIN: todos los pedidos, filtro por estado y cambio de estado |
| `categorias.html` | ADMIN | Alta, edición y baja de categorías |
| `login.html` y `registro.html` | Visitantes | Iniciar sesión y crear cuenta |

Usuarios de prueba: `admin@aracnido.com` con `admin1234`, y `peter@dailybugle.com` con `peter1234`.

## Cómo funciona

- El token y los datos del usuario se guardan en `localStorage`. Cada petición a la API lo envía. Si el token vence, se vuelve al login.
- El carrito también se guarda en `localStorage`, solo con ids y cantidades. Los precios y el stock se piden a la API cada vez que se abre el carrito.
- Las imágenes de los productos se guardan en la carpeta `img/`. En el campo "Imagen" del producto se escribe, por ejemplo, `img/traje.jpg`, o una URL completa.
- Los textos que vienen de la API se muestran como texto y no como HTML.
- Los permisos reales los controla la API. Ocultar un botón en la pantalla es solo una comodidad.

## Archivos

- `css/styles.css`: estilos y colores del tema oscuro.
- `img/`: imágenes de los productos.
- `js/api.js`: llamadas a la API y manejo de la sesión.
- `js/ui.js`: funciones comunes (crear elementos, formato de moneda, avisos).
- `js/carrito.js`: carrito de compras.
- `js/navbar.js`: barra de navegación. Para agregar una página, se suma a la lista `ENLACES`.
- Un archivo `.js` por página: `productos.js`, `pedidos.js`, `categorias.js`, `carrito-page.js`, `inicio.js` y `auth-forms.js`.
