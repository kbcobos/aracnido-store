# Frontend · Arácnido Store

HTML + CSS + JavaScript puro (sin build). Se conecta a la API en `http://localhost:8080/api`.

## Cómo abrirlo
1. Levantá la API (`api/`).
2. En VS Code, clic derecho en `index.html` → **Open with Live Server** (puerto 5500, ya permitido por CORS).

No abras los `.html` con doble clic (`file://`): el navegador bloquea las llamadas a la API.

## Estructura
- `index.html`, `productos.html`, `login.html`, `registro.html`
- `css/styles.css`: tema oscuro (variables en `:root`)
- `js/ui.js`: utilidades (crear elementos sin riesgo de XSS, moneda, avisos)
- `js/api.js`: `api()` agrega el token JWT y traduce errores; sesión en `localStorage`
- `js/navbar.js`: barra común (para sumar páginas, editá `ENLACES`)
