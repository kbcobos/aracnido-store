// Utilidades de interfaz compartidas por todas las páginas.

/** Crea un elemento DOM. Los textos se insertan como texto (nunca como HTML): evita XSS. */
function el(tag, props = {}, ...hijos) {
  const n = document.createElement(tag);
  for (const [k, v] of Object.entries(props)) {
    if (k === "class") n.className = v;
    else if (k.startsWith("on")) n.addEventListener(k.slice(2), v);
    else if (v === true) n.setAttribute(k, "");
    else if (v !== false && v != null) n.setAttribute(k, v);
  }
  for (const h of hijos.flat()) {
    if (h == null || h === false) continue;
    n.append(h.nodeType ? h : document.createTextNode(h));
  }
  return n;
}

const formatoMoneda = new Intl.NumberFormat("es-AR", { style: "currency", currency: "ARS" });
function moneda(n) {
  return formatoMoneda.format(Number(n));
}

/**
 * Devuelve la ruta de imagen solo si es segura: una ruta local "img/archivo.jpg"
 * (carpeta frontend/img) o una URL http(s). Bloquea javascript: y similares.
 */
function urlSegura(u) {
  if (!u) return null;
  const t = String(u).trim();
  if (/^img\/[\w\-. ]+$/.test(t) && !t.includes("..")) return t;
  try {
    const url = new URL(t);
    return url.protocol === "http:" || url.protocol === "https:" ? url.href : null;
  } catch {
    return null;
  }
}

/** <img> del producto; si el archivo no carga, se quita y queda el fondo decorativo. */
function imagenProducto(src, alt) {
  if (!src) return null;
  const img = el("img", { src, alt, loading: "lazy" });
  img.addEventListener("error", () => img.remove());
  return img;
}

let temporizadorToast;
/** Aviso breve abajo de la pantalla. tipo: "ok" | "error". */
function toast(mensaje, tipo = "ok") {
  let t = document.getElementById("toast");
  if (!t) {
    t = el("div", { id: "toast", role: "status", "aria-live": "polite" });
    document.body.append(t);
  }
  t.textContent = mensaje;
  t.className = "toast toast-" + tipo + " visible";
  clearTimeout(temporizadorToast);
  temporizadorToast = setTimeout(() => t.classList.remove("visible"), 4000);
}

/** Texto de un error de la API: el mensaje y, si hay, el detalle por campo. */
function textoError(e) {
  const detalle = e.errores ? Object.values(e.errores).join(". ") : "";
  return detalle ? `${e.message}: ${detalle}` : e.message;
}
