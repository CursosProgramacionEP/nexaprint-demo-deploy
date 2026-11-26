const numberFormatter = new Intl.NumberFormat('es', { maximumFractionDigits: 2 });
const dateFormatter = new Intl.DateTimeFormat('es', { dateStyle: 'medium', timeStyle: 'short' });
/**
 * Presenta una cantidad en formato español con un máximo de dos decimales.
 *
 * @param {number|string} value Cantidad que se mostrará.
 * @returns {string} Cantidad formateada; cero si no es convertible.
 * @author Grupo 07
 */
export const number = value => numberFormatter.format(Number(value) || 0);
/**
 * Formatea una fecha de la API y evita mostrar fechas inválidas o ausentes.
 *
 * @param {string|null} value Fecha que se desea presentar.
 * @returns {string} Fecha legible o mensaje de ausencia.
 * @author Grupo 07
 */
export function date(value) {
  if (!value) return 'Sin registrar';
  const parsed = new Date(value);
  return Number.isNaN(parsed.getTime()) ? 'Fecha no disponible' : dateFormatter.format(parsed);
}
/**
 * Obtiene hasta dos iniciales de un nombre para las vistas que las necesitan.
 *
 * @param {string} name Nombre completo.
 * @returns {string} Iniciales en mayúsculas.
 * @author Grupo 07
 */
export const initials = name => (name || 'Usuario').trim().split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase();
/**
 * Busca una coincidencia parcial ignorando mayúsculas y tildes.
 *
 * @param {string} query Texto buscado.
 * @param {...*} values Valores de las columnas que se consultan.
 * @returns {boolean} true si al menos un valor contiene la búsqueda.
 * @author Grupo 07
 */
export const includesText = (query, ...values) => {
  const normalize = value => String(value || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  return values.some(value => normalize(value).includes(normalize(query)));
};
/**
 * Construye el código visual del trabajo a partir de su identificador.
 *
 * @param {number|string} id Identificador persistido del trabajo.
 * @returns {string} Código como NEX-0001.
 * @author Grupo 07
 */
export const jobCode = id => `NEX-${String(id).padStart(4, '0')}`;

