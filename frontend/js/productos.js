// Página de productos: catálogo público; el ADMIN además crea, edita y borra.

const estado = { productos: [], categorias: [], categoriaId: null, texto: "" };
const grilla = document.getElementById("grilla");
const filtros = document.getElementById("filtros");
const dialogo = document.getElementById("dialogo");
const form = document.getElementById("form-producto");
const avisoForm = document.getElementById("aviso-form");
const admin = esAdmin();

async function cargar() {
  try {
    const [productos, categorias] = await Promise.all([api("/productos"), api("/categorias")]);
    estado.productos = productos;
    estado.categorias = categorias;
    const pre = Number(new URLSearchParams(location.search).get("categoria"));
    if (estado.categoriaId === null && categorias.some((c) => c.id === pre)) estado.categoriaId = pre;
    dibujarFiltros();
    dibujarSelectCategorias();
    dibujar();
  } catch (e) {
    grilla.replaceChildren(el("p", { class: "vacio" }, textoError(e)));
  }
}

function dibujarFiltros() {
  const chip = (texto, id) =>
    el("button", {
      type: "button",
      class: "chip" + (estado.categoriaId === id ? " activo" : ""),
      "aria-pressed": String(estado.categoriaId === id),
      onclick: () => { estado.categoriaId = id; dibujarFiltros(); dibujar(); },
    }, texto);
  filtros.replaceChildren(chip("Todas", null), ...estado.categorias.map((c) => chip(c.nombre, c.id)));
}

function dibujarSelectCategorias() {
  const sel = form.elements.categoriaId;
  sel.replaceChildren(el("option", { value: "" }, "Elegí una categoría"),
    ...estado.categorias.map((c) => el("option", { value: c.id }, c.nombre)));
}

function visibles() {
  const t = estado.texto.trim().toLowerCase();
  return estado.productos.filter((p) =>
    (estado.categoriaId === null || p.categoriaId === estado.categoriaId) &&
    (!t || p.nombre.toLowerCase().includes(t)));
}

function dibujar() {
  const lista = visibles();
  if (!lista.length) {
    grilla.replaceChildren(el("p", { class: "vacio" },
      estado.productos.length ? "Ningún producto coincide con la búsqueda." : "Todavía no hay productos cargados."));
    return;
  }
  grilla.replaceChildren(...lista.map(tarjeta));
}

function tarjeta(p) {
  const src = urlSegura(p.imagenUrl);
  const stock = p.stock === 0
    ? el("span", { class: "stock agotado" }, "Sin stock")
    : p.stock < 5
      ? el("span", { class: "stock bajo" }, `Quedan ${p.stock}`)
      : el("span", { class: "stock" }, `${p.stock} disponibles`);

  return el("article", { class: "tarjeta" },
    el("div", { class: "foto" }, src ? el("img", { src, alt: p.nombre, loading: "lazy" }) : null),
    el("div", { class: "cuerpo" },
      el("p", { class: "categoria" }, p.categoriaNombre || "Sin categoría"),
      el("h3", {}, p.nombre),
      el("p", { class: "descripcion" }, p.descripcion || ""),
      el("div", { class: "pie" }, el("strong", { class: "precio" }, moneda(p.precio)), stock),
      el("div", { class: "acciones" },
        p.stock > 0 ? el("button", { type: "button", class: "btn btn-azul", onclick: () => agregar(p) }, "Agregar al carrito") : null,
        admin ? el("button", { type: "button", class: "btn btn-fantasma", onclick: () => abrirForm(p) }, "Editar") : null,
        admin ? el("button", { type: "button", class: "btn btn-peligro", onclick: () => borrar(p) }, "Eliminar") : null)
    ));
}

function agregar(p) {
  if (agregarAlCarrito(p.id, 1, p.stock)) toast(`${p.nombre} agregado al carrito`);
  else toast("Ya tenés en el carrito todo el stock disponible", "error");
}

function abrirForm(p) {
  form.reset();
  avisoForm.hidden = true;
  form.dataset.id = p ? p.id : "";
  document.getElementById("titulo-form").textContent = p ? "Editar producto" : "Nuevo producto";
  if (p) {
    form.elements.nombre.value = p.nombre;
    form.elements.descripcion.value = p.descripcion || "";
    form.elements.precio.value = p.precio;
    form.elements.stock.value = p.stock;
    form.elements.imagenUrl.value = p.imagenUrl || "";
    form.elements.categoriaId.value = p.categoriaId ?? "";
  }
  dialogo.showModal();
}

form.addEventListener("submit", async (ev) => {
  ev.preventDefault();
  const f = form.elements;
  const cuerpo = {
    nombre: f.nombre.value.trim(),
    descripcion: f.descripcion.value.trim() || null,
    precio: f.precio.value === "" ? null : Number(f.precio.value),
    stock: f.stock.value === "" ? null : Number(f.stock.value),
    imagenUrl: f.imagenUrl.value.trim() || null,
    categoriaId: f.categoriaId.value === "" ? null : Number(f.categoriaId.value),
  };
  const id = form.dataset.id;
  try {
    await api(id ? `/productos/${id}` : "/productos", { metodo: id ? "PUT" : "POST", cuerpo });
    dialogo.close();
    toast(id ? "Producto actualizado" : "Producto creado");
    await cargar();
  } catch (e) {
    avisoForm.textContent = textoError(e);
    avisoForm.hidden = false;
  }
});

async function borrar(p) {
  if (!confirm(`¿Eliminar "${p.nombre}"?`)) return;
  try {
    await api(`/productos/${p.id}`, { metodo: "DELETE" });
    toast("Producto eliminado");
    await cargar();
  } catch (e) {
    toast(textoError(e), "error");
  }
}

document.getElementById("buscar").addEventListener("input", (ev) => {
  estado.texto = ev.target.value;
  dibujar();
});
document.getElementById("cancelar").addEventListener("click", () => dialogo.close());

if (admin) {
  const nuevo = document.getElementById("nuevo");
  nuevo.hidden = false;
  nuevo.addEventListener("click", () => abrirForm(null));
}

cargar();
