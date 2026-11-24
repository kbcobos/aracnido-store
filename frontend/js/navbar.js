// Barra de navegación común. Se dibuja según haya sesión y según el rol.
// Para sumar una página nueva, agregala a ENLACES.

const ENLACES = [
  { texto: "Inicio", href: "index.html" },
  { texto: "Productos", href: "productos.html" },
];

(function dibujarNavbar() {
  const cont = document.getElementById("navbar");
  if (!cont) return;
  const sesion = leerSesion();
  const actual = location.pathname.split("/").pop() || "index.html";

  const enlaces = ENLACES.map((e) =>
    el("a", { href: e.href, class: e.href === actual ? "activo" : "", "aria-current": e.href === actual ? "page" : null }, e.texto)
  );

  const derecha = sesion
    ? [
        el("span", { class: "usuario" }, sesion.nombre, sesion.rol === "ADMIN" ? el("span", { class: "etiqueta-admin" }, "Admin") : null),
        el("button", { class: "btn btn-fantasma", type: "button", onclick: () => cerrarSesion("index.html") }, "Cerrar sesión"),
      ]
    : [
        el("a", { href: "login.html", class: "btn btn-fantasma" }, "Iniciar sesión"),
        el("a", { href: "registro.html", class: "btn btn-rojo" }, "Crear cuenta"),
      ];

  cont.append(
    el("nav", { class: "barra", "aria-label": "Principal" },
      el("a", { href: "index.html", class: "marca" }, "Arácnido Store"),
      el("div", { class: "enlaces" }, enlaces),
      el("div", { class: "sesion" }, derecha)
    )
  );
})();
