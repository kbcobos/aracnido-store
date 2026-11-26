// Inicio: categorías y algunos productos destacados.

(async function () {
  const cats = document.getElementById("cats");
  const dest = document.getElementById("destacados-lista");
  try {
    const [categorias, productos] = await Promise.all([api("/categorias"), api("/productos")]);
    cats.replaceChildren(...categorias.map((c) =>
      el("a", { class: "chip", href: "productos.html?categoria=" + c.id }, c.nombre)));
    const lista = productos.filter((p) => p.stock > 0).slice(0, 3);
    dest.replaceChildren(...(lista.length ? lista.map(mini) : [el("p", { class: "vacio" }, "Pronto vamos a sumar productos.")]));
  } catch {
    document.getElementById("catalogo-inicio").hidden = true; // si la API no responde, queda solo el hero
  }
})();

function mini(p) {
  const src = urlSegura(p.imagenUrl);
  return el("a", { class: "tarjeta tarjeta-link", href: "productos.html?categoria=" + (p.categoriaId ?? "") },
    el("div", { class: "foto" }, src ? el("img", { src, alt: p.nombre, loading: "lazy" }) : null),
    el("div", { class: "cuerpo" },
      el("p", { class: "categoria" }, p.categoriaNombre || "Sin categoría"),
      el("h3", {}, p.nombre),
      el("div", { class: "pie" }, el("strong", { class: "precio" }, moneda(p.precio)))));
}
