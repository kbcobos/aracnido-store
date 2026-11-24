// Login y registro (misma lógica, cambia el endpoint).

(function () {
  const form = document.getElementById("form-auth");
  const aviso = document.getElementById("aviso");
  const modo = form.dataset.modo; // "login" | "registro"

  if (leerSesion()) location.replace("productos.html");
  if (new URLSearchParams(location.search).has("vencida")) {
    aviso.textContent = "Tu sesión venció. Iniciá sesión de nuevo.";
    aviso.hidden = false;
  }

  form.addEventListener("submit", async (ev) => {
    ev.preventDefault();
    aviso.hidden = true;
    const datos = Object.fromEntries(new FormData(form));
    const boton = form.querySelector("button[type=submit]");
    boton.disabled = true;
    try {
      const ruta = modo === "login" ? "/auth/login" : "/auth/register";
      const r = await api(ruta, { metodo: "POST", cuerpo: datos, auth: false });
      guardarSesion(r);
      location.href = "productos.html";
    } catch (e) {
      aviso.textContent = textoError(e);
      aviso.hidden = false;
      boton.disabled = false;
    }
  });
})();
