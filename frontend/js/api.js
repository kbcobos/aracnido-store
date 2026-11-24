// Acceso a la API y manejo de la sesión (token JWT en localStorage).

const API = "http://localhost:8080/api";
const CLAVE_SESION = "aracnido.sesion";

function leerSesion() {
  try {
    return JSON.parse(localStorage.getItem(CLAVE_SESION));
  } catch {
    return null;
  }
}

function guardarSesion(datos) {
  try {
    localStorage.setItem(CLAVE_SESION, JSON.stringify(datos));
  } catch { /* sin almacenamiento: la sesión dura solo esta página */ }
}

function cerrarSesion(destino = "login.html") {
  try {
    localStorage.removeItem(CLAVE_SESION);
  } catch { /* nada */ }
  location.href = destino;
}

function esAdmin() {
  return leerSesion()?.rol === "ADMIN";
}

class ApiError extends Error {
  constructor(status, mensaje, errores) {
    super(mensaje);
    this.status = status;
    this.errores = errores;
  }
}

/**
 * Llama a la API. Manda el token si hay sesión (auth = true).
 * Lanza ApiError con el mensaje del JSON de error de la API.
 * Si el token venció (401 con sesión), cierra la sesión y vuelve al login.
 */
async function api(ruta, { metodo = "GET", cuerpo, auth = true } = {}) {
  const headers = {};
  if (cuerpo !== undefined) headers["Content-Type"] = "application/json";
  const sesion = leerSesion();
  if (auth && sesion?.token) headers.Authorization = "Bearer " + sesion.token;

  let resp;
  try {
    resp = await fetch(API + ruta, {
      method: metodo,
      headers,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    });
  } catch {
    throw new ApiError(0, "No se pudo conectar con la API. Verificá que esté corriendo en localhost:8080.");
  }

  if (resp.status === 204) return null;
  const texto = await resp.text();
  let datos = null;
  try {
    datos = texto ? JSON.parse(texto) : null;
  } catch { /* respuesta que no es JSON */ }

  if (!resp.ok) {
    if (resp.status === 401 && auth && sesion) {
      cerrarSesion("login.html?vencida=1");
    }
    throw new ApiError(resp.status, datos?.mensaje || "Error " + resp.status, datos?.errores);
  }
  return datos;
}
