import { request } from '../../shared/api.js';
export const inventoryApi = {
  list: signal => request('/insumos', { signal }),
  alerts: signal => request('/insumos/alertas', { signal }),
  save: (values, id) => request(id ? `/insumos/${id}` : '/insumos', { method: id ? 'PUT' : 'POST', body: values }),
  remove: id => request(`/insumos/${id}`, { method: 'DELETE' }),
  move: (id, values) => request(`/insumos/${id}/movimientos`, { method: 'POST', body: values }),
  movements: signal => request('/insumos/movimientos', { signal }),
};
/**
 * Convierte las cantidades del formulario a números y verifica el stock contra la capacidad.
 *
 * @param {Object} values Valores de texto obtenidos del formulario.
 * @returns {Object} Datos del insumo listos para enviarse como JSON.
 * @throws {Error} Si las cantidades no son finitas, son negativas o exceden la capacidad.
 * @author Grupo 07
 */
export function supplyPayload(values) {
  const data = { nombre: values.nombre.trim(), categoria: values.categoria, unidadMedida: values.unidadMedida,
    stockActual: Number(values.stockActual), stockMinimo: Number(values.stockMinimo), capacidadMaxima: Number(values.capacidadMaxima) };
  if ([data.stockActual, data.stockMinimo, data.capacidadMaxima].some(value => !Number.isFinite(value) || value < 0))
    throw new Error('Las cantidades deben ser números mayores o iguales a cero.');
  if (data.stockActual > data.capacidadMaxima || data.stockMinimo > data.capacidadMaxima)
    throw new Error('El stock y el mínimo no pueden superar la capacidad máxima.');
  const costo = values.costoUnitario == null ? '' : String(values.costoUnitario).trim();
  if (costo && !/^\d{1,15}(\.\d{1,4})?$/.test(costo))
    throw new Error('El costo debe ser positivo o cero, con hasta cuatro decimales.');
  data.costoUnitario = costo || null;
  return data;
}

