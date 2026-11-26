const BASE = (import.meta.env?.VITE_API_URL || '/api').replace(/\/$/, '');
export const SESSION_KEY = 'nexaprint_session';
export const SESSION_EXPIRED = 'nexaprint:session-expired';

export const session = {
  get: () => sessionStorage.getItem(SESSION_KEY),
  set: token => sessionStorage.setItem(SESSION_KEY, token),
  clear: () => sessionStorage.removeItem(SESSION_KEY),
};

export class ApiError extends Error {
/**
 * Conserva el estado HTTP y los errores por campo para mostrarlos en los formularios.
 *
 * @param {string} message Mensaje legible del error.
 * @param {number} [status=0] Estado HTTP; cero representa un fallo de conexión.
 * @param {Object} [fields] Errores de validación por nombre de campo.
 * @author Grupo 07
 */
  constructor(message, status = 0, fields = {}) {
    super(message);
    this.status = status;
    this.fields = fields;
  }
}

/**
 * Envía una petición a la API, agrega el JWT cuando corresponde y traduce fallos a errores legibles.
 *
 * @param {string} path Ruta relativa al prefijo /api.
 * @param {Object} [options] Método, cuerpo, señal de cancelación y opciones de respuesta o acceso público.
 * @returns {Promise<Object|Blob|null>} JSON, archivo binario o null para HTTP 204.
 * @throws {ApiError} Si falla la conexión o la API rechaza la operación.
 * @author Grupo 07
 */
export async function request(path, { method = 'GET', body, signal, binary = false, publicRequest = false } = {}) {
  const headers = new Headers();
  const token = session.get();
  if (token && !publicRequest) headers.set('Authorization', `Bearer ${token}`);
  if (body !== undefined && !(body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
    body = JSON.stringify(body);
  }
  let response;
  try {
    response = await fetch(`${BASE}${path}`, { method, body, headers, signal });
  } catch (error) {
    if (error.name === 'AbortError') throw error;
    throw new ApiError('No pudimos conectar con el servidor. Comprueba que el backend esté iniciado e inténtalo de nuevo.');
  }
  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    if (response.status === 401 && !publicRequest) {
      session.clear();
      window.dispatchEvent(new Event(SESSION_EXPIRED));
    }
    const fallback = response.status === 403 ? 'Tu cuenta no tiene permiso para esta acción.' : 'No se pudo completar la operación.';
    const details = Object.values(data.errores || {}).join(' · ');
    throw new ApiError(details || data.mensaje || fallback, response.status, data.errores);
  }
  if (response.status === 204) return null;
  return binary ? response.blob() : response.json();
}

