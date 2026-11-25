// Carrito de compras en localStorage: solo guarda { productoId, cantidad }.
// Nombre, precio y stock se piden a la API al mostrar el carrito (siempre actuales).

const CLAVE_CARRITO = "aracnido.carrito";
let carritoEnMemoria = []; // respaldo si el navegador no deja usar localStorage

function leerCarrito() {
  try {
    const c = JSON.parse(localStorage.getItem(CLAVE_CARRITO));
    if (Array.isArray(c)) {
      return c.filter((i) => Number.isInteger(i.productoId) && Number.isInteger(i.cantidad) && i.cantidad > 0);
    }
    return [];
  } catch {
    return carritoEnMemoria;
  }
}

function guardarCarrito(items) {
  carritoEnMemoria = items;
  try {
    localStorage.setItem(CLAVE_CARRITO, JSON.stringify(items));
  } catch { /* se usa la memoria */ }
  window.dispatchEvent(new Event("carrito:cambio"));
}

function contarCarrito() {
  return leerCarrito().reduce((n, i) => n + i.cantidad, 0);
}

/** Suma unidades sin pasar del stock. Devuelve true si se agregó algo. */
function agregarAlCarrito(productoId, cantidad, stock) {
  const items = leerCarrito();
  const item = items.find((i) => i.productoId === productoId);
  const actual = item ? item.cantidad : 0;
  const nueva = Math.min(actual + cantidad, stock);
  if (nueva === actual) return false;
  if (item) item.cantidad = nueva;
  else items.push({ productoId, cantidad: nueva });
  guardarCarrito(items);
  return true;
}

function fijarCantidad(productoId, cantidad) {
  const items = leerCarrito().map((i) => (i.productoId === productoId ? { ...i, cantidad } : i))
    .filter((i) => i.cantidad > 0);
  guardarCarrito(items);
}

function quitarDelCarrito(productoId) {
  guardarCarrito(leerCarrito().filter((i) => i.productoId !== productoId));
}

function vaciarCarrito() {
  guardarCarrito([]);
}
