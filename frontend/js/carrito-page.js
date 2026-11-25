// Página del carrito: muestra los productos, permite cambiar cantidades y confirmar el pedido.

const cont = document.getElementById("carrito");
let catalogo = new Map();

async function cargar() {
  try {
    const productos = await api("/productos");
    catalogo = new Map(productos.map((p) => [p.id, p]));
  } catch (e) {
    cont.replaceChildren(el("p", { class: "vacio" }, textoError(e)));
    return;
  }
  sincronizar();
  dibujar();
}

/** Quita del carrito lo que ya no existe o no tiene stock, y ajusta cantidades al stock actual. */
function sincronizar() {
  const avisos = [];
  const items = [];
  for (const i of leerCarrito()) {
    const p = catalogo.get(i.productoId);
    if (!p || p.stock === 0) {
      avisos.push(`${p ? p.nombre : "Un producto"} ya no está disponible y se quitó del carrito.`);
      continue;
    }
    if (i.cantidad > p.stock) {
      avisos.push(`De ${p.nombre} solo quedan ${p.stock}: ajustamos la cantidad.`);
      items.push({ ...i, cantidad: p.stock });
    } else {
      items.push(i);
    }
  }
  if (avisos.length) {
    guardarCarrito(items);
    avisos.forEach((a) => toast(a, "error"));
  }
}

function dibujar() {
  const items = leerCarrito();
  if (!items.length) {
    cont.replaceChildren(el("div", { class: "panel vacio-carrito" },
      el("p", {}, "Tu carrito está vacío."),
      el("a", { class: "btn btn-rojo", href: "productos.html" }, "Ver productos")));
    return;
  }
  let total = 0;
  const filas = items.map((i) => {
    const p = catalogo.get(i.productoId);
    const subtotal = Number(p.precio) * i.cantidad;
    total += subtotal;
    return el("div", { class: "linea" },
      el("div", { class: "linea-info" },
        el("strong", {}, p.nombre),
        el("span", { class: "suave" }, moneda(p.precio) + " c/u")),
      el("div", { class: "cantidad", role: "group", "aria-label": "Cantidad de " + p.nombre },
        el("button", { type: "button", class: "btn btn-fantasma", "aria-label": "Quitar una unidad",
          onclick: () => { fijarCantidad(p.id, i.cantidad - 1); dibujar(); } }, "−"),
        el("span", { class: "num" }, String(i.cantidad)),
        el("button", { type: "button", class: "btn btn-fantasma", "aria-label": "Sumar una unidad",
          disabled: i.cantidad >= p.stock,
          onclick: () => { fijarCantidad(p.id, i.cantidad + 1); dibujar(); } }, "+")),
      el("strong", { class: "subtotal" }, moneda(subtotal)),
      el("button", { type: "button", class: "btn btn-peligro", onclick: () => { quitarDelCarrito(p.id); dibujar(); } }, "Quitar"));
  });

  const confirmar = el("button", { type: "button", class: "btn btn-rojo", id: "confirmar", onclick: confirmarPedido }, "Confirmar pedido");
  cont.replaceChildren(
    el("div", { class: "lineas" }, filas),
    el("div", { class: "resumen panel" },
      el("div", { class: "total" }, el("span", {}, "Total"), el("strong", {}, moneda(total))),
      leerSesion() ? null : el("p", { class: "suave" }, "Para confirmar el pedido necesitás iniciar sesión. Tu carrito se conserva."),
      confirmar,
      el("button", { type: "button", class: "btn btn-fantasma", onclick: () => { vaciarCarrito(); dibujar(); } }, "Vaciar carrito")));
}

async function confirmarPedido() {
  if (!leerSesion()) {
    location.href = "login.html";
    return;
  }
  const boton = document.getElementById("confirmar");
  boton.disabled = true;
  try {
    const pedido = await api("/pedidos", {
      metodo: "POST",
      cuerpo: { itemsPedido: leerCarrito().map((i) => ({ productoId: i.productoId, cantidad: i.cantidad })) },
    });
    vaciarCarrito();
    cont.replaceChildren(el("div", { class: "panel confirmado" },
      el("h2", {}, "Pedido confirmado"),
      el("p", {}, `Tu pedido #${pedido.id} por ${moneda(pedido.total)} quedó ${pedido.estado.toLowerCase()}.`),
      el("a", { class: "btn btn-rojo", href: "productos.html" }, "Seguir comprando")));
  } catch (e) {
    toast(textoError(e), "error");
    boton.disabled = false;
    await cargar(); // el stock pudo cambiar
  }
}

cargar();
