// Gestión de categorías (solo ADMIN).

const lista = document.getElementById("lista");
const dialogo = document.getElementById("dialogo");
const form = document.getElementById("form-categoria");
const avisoForm = document.getElementById("aviso-form");

async function cargar() {
  try {
    const cats = await api("/categorias");
    lista.replaceChildren(...(cats.length
      ? cats.map(fila)
      : [el("p", { class: "vacio" }, "Todavía no hay categorías. Creá la primera.")]));
  } catch (e) {
    lista.replaceChildren(el("p", { class: "vacio" }, textoError(e)));
  }
}

function fila(c) {
  return el("div", { class: "fila" },
    el("span", { class: "fila-nombre" }, c.nombre),
    el("div", { class: "acciones" },
      el("button", { type: "button", class: "btn btn-fantasma", onclick: () => abrirForm(c) }, "Editar"),
      el("button", { type: "button", class: "btn btn-peligro", onclick: () => borrar(c) }, "Eliminar")));
}

function abrirForm(c) {
  form.reset();
  avisoForm.hidden = true;
  form.dataset.id = c ? c.id : "";
  document.getElementById("titulo-form").textContent = c ? "Editar categoría" : "Nueva categoría";
  if (c) form.elements.nombre.value = c.nombre;
  dialogo.showModal();
}

form.addEventListener("submit", async (ev) => {
  ev.preventDefault();
  const id = form.dataset.id;
  try {
    await api(id ? `/categorias/${id}` : "/categorias", {
      metodo: id ? "PUT" : "POST",
      cuerpo: { nombre: form.elements.nombre.value.trim() },
    });
    dialogo.close();
    toast(id ? "Categoría actualizada" : "Categoría creada");
    await cargar();
  } catch (e) {
    avisoForm.textContent = textoError(e);
    avisoForm.hidden = false;
  }
});

async function borrar(c) {
  if (!confirm(`¿Eliminar la categoría "${c.nombre}"?`)) return;
  try {
    await api(`/categorias/${c.id}`, { metodo: "DELETE" });
    toast("Categoría eliminada");
    await cargar();
  } catch (e) {
    toast(textoError(e), "error");
  }
}

document.getElementById("cancelar").addEventListener("click", () => dialogo.close());

if (esAdmin()) {
  document.getElementById("contenido").hidden = false;
  document.getElementById("nueva").addEventListener("click", () => abrirForm(null));
  cargar();
} else {
  const aviso = document.getElementById("sin-permiso");
  aviso.hidden = false;
  if (!leerSesion()) aviso.append(" ", el("a", { href: "login.html" }, "Iniciá sesión"), ".");
}
