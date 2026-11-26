import { jobsApi, printersApi } from '../produccion/productionService.js';
import { inventoryApi } from '../inventario/inventoryService.js';
import { number } from '../../shared/format.js';
import { jobStates, printerStates, units } from '../../shared/catalogs.js';

/**
 * Construye avisos según el rol: trabajos propios, impresoras o reposición de stock en el mínimo o por debajo.
 *
 * @param {string} role Rol de la cuenta autenticada.
 * @param {Object[]} records Registros devueltos por la API autorizada.
 * @returns {Object[]} Avisos con título, estado y ruta de navegación.
 * @author Grupo 07
 */
export function notificationItems(role, records) {
  if (role === 'CLIENTE') {
    return [...records].sort((a, b) => b.id - a.id).map(job => ({
      id: job.id, title: job.titulo,
      detail: 'Estado actual: ' + (jobStates[job.estado] || job.estado),
      state: job.estado, path: '/produccion',
    }));
  }
  if (role === 'OPERADOR') {
    return records.map(printer => ({
      id: printer.id, title: printer.nombre,
      detail: 'Estado actual: ' + (printerStates[printer.estado] || printer.estado),
      state: printer.estado, path: '/impresoras',
    }));
  }
  if (role === 'ADMIN') {
    return records.filter(item => item.stockActual <= item.stockMinimo)
      .sort((a, b) => a.stockActual - b.stockActual)
      .map(item => ({
        id: item.id, title: item.nombre,
        detail: 'Reposición: ' + number(item.stockActual) + ' ' + (units[item.unidadMedida] || '') +
          ' · Mínimo ' + number(item.stockMinimo),
        state: item.stockActual === 0 ? 'SIN_STOCK' : 'STOCK_BAJO',
        path: '/inventario?alertas=1',
      }));
  }
  return [];
}

/**
 * Consulta únicamente el recurso de notificaciones autorizado para el rol actual.
 *
 * @param {Object} user Cuenta autenticada con su rol.
 * @param {AbortSignal} signal Señal para cancelar la petición.
 * @returns {Promise<Object[]>} Avisos actuales del recurso.
 * @author Grupo 07
 */
export async function loadNotifications(user, signal) {
  let records;
  if (user.rol === 'CLIENTE') records = await jobsApi.list(signal);
  else if (user.rol === 'OPERADOR') records = await printersApi.list(signal);
  else if (user.rol === 'ADMIN') records = await inventoryApi.list(signal);
  else return [];
  return notificationItems(user.rol, records);
}
