// Pedidos. Cliente: su historial. Admin: todos los pedidos, con filtro y cambio de estado.

const sesion = leerSesion();
const admin = esAdmin();
const contPedidos = document.getElementById("pedidos");
const contFiltros = document.getElementById("filtros");
const ESTADOS = ["PENDIENTE", "CONFIRMADO", "ENVIADO", "ENTREGADO", "CANCELADO"];
const SIGUIENTES = {
  PENDIENTE: ["CONFIRMADO", "CANCELADO"],
  CONFIRMADO: ["ENVIADO", "CANCELADO"],
  ENVIADO: ["ENTREGADO"],
  ENTREGADO: [],
  CANCELADO: [],
};
const ACCION = { CONFIRMADO: "Confirmar", ENVIADO: "Marcar enviado", ENTREGADO: "Marcar entregado", CANCELADO: "Cancelar pedido" };
const NOMBRE = { PENDIENTE: "Pendiente", CONFIRMADO: "Confirmado", ENVIADO: "Enviado", ENTREGADO: "Entregado", CANCELADO: "Cancelado" };

let pedidos = [];
let filtro = null;

async function cargar() {
  try {
    pedidos = await api(admin ? "/pedidos" : `/usuarios/${sesion.id}/pedidos`);
    dibujarFiltros();
    dibujar();
  } catch (e) {
    contPedidos.replaceChildren(el("p", { class: "vacio" }, textoError(e)));
  }
}

function dibujarFiltros() {
  if (!admin) return;
  contFiltros.hidden = false;
  const chip = (texto, valor) =>
    el("button", {
      type: "button", class: "chip" + (filtro === valor ? " activo" : ""), "aria-pressed": String(filtro === valor),
      onclick: () => { filtro = valor; dibujarFiltros(); dibujar(); },
    }, texto);
  contFiltros.replaceChildren(chip("Todos", null), ...ESTADOS.map((s) => chip(NOMBRE[s], s)));
}

function dibujar() {
  const lista = pedidos.filter((p) => !filtro || p.estado === filtro);
  if (!lista.length) {
    contPedidos.replaceChildren(el("div", { class: "panel vacio-carrito" },
      el("p", {}, pedidos.length ? "No hay pedidos con ese estado." : "Todavía no hay pedidos."),
      admin ? null : el("a", { class: "btn btn-rojo", href: "productos.html" }, "Ver productos")));
    return;
  }
  contPedidos.replaceChildren(...lista.map(tarjeta));
}

function tarjeta(p) {
  const fecha = new Date(p.fecha).toLocaleString("es-AR", { dateStyle: "medium", timeStyle: "short" });
  return el("article", { class: "pedido" },
    el("header", { class: "pedido-cab" },
      el("div", {},
        el("h2", {}, "Pedido #" + p.id),
        el("p", { class: "suave" }, fecha + (admin ? " · " + p.usuarioNombre : ""))),
      el("span", { class: "estado estado-" + p.estado.toLowerCase() }, NOMBRE[p.estado])),
    el("ul", { class: "items" }, p.items.map((i) =>
      el("li", {},
        el("span", {}, `${i.cantidad} × ${i.productoNombre}`),
        el("span", { class: "suave" }, moneda(i.subtotal))))),
    el("footer", { class: "pedido-pie" },
      el("strong", { class: "precio" }, "Total " + moneda(p.total)),
      admin && SIGUIENTES[p.estado].length
        ? el("div", { class: "acciones" }, SIGUIENTES[p.estado].map((s) =>
            el("button", {
              type: "button", class: s === "CANCELADO" ? "btn btn-peligro" : "btn btn-azul",
              onclick: () => cambiarEstado(p, s),
            }, ACCION[s])))
        : null));
}

async function cambiarEstado(p, nuevo) {
  if (nuevo === "CANCELADO" && !confirm(`¿Cancelar el pedido #${p.id}? El stock vuelve al catálogo.`)) return;
  try {
    const actualizado = await api(`/pedidos/${p.id}/estado`, { metodo: "PATCH", cuerpo: { estado: nuevo } });
    pedidos = pedidos.map((x) => (x.id === actualizado.id ? actualizado : x));
    toast(`Pedido #${p.id}: ${NOMBRE[nuevo].toLowerCase()}`);
    dibujar();
  } catch (e) {
    toast(textoError(e), "error");
  }
}

if (!sesion) {
  document.getElementById("sin-sesion").hidden = false;
} else {
  if (admin) document.getElementById("titulo").textContent = "Pedidos";
  cargar();
}
