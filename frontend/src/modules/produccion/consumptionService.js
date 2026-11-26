import { request } from '../../shared/api.js';

export const consumptionsApi = {
  list: (id, signal) => request(`/trabajos/${id}/consumos`, { signal }),
  create: (id, values) => request(`/trabajos/${id}/consumos`, { method: 'POST', body: values }),
};
export const canViewConsumptions = (user, job) => user?.rol === 'ADMIN'
  || (user?.rol === 'OPERADOR' && user.id === job.operadorId);
export const canRecordConsumption = (user, job) => ['EN_PROCESO', 'PAUSADO'].includes(job.estado)
  && (user?.rol === 'ADMIN'
    || (user?.rol === 'OPERADOR' && Number(user.id) === Number(job.operadorId)));

export function consumptionPayload(values, supplies) {
  const insumoId = Number(values.insumoId);
  const insumo = supplies.find(item => item.id === insumoId);
  const cantidad = String(values.cantidad || '').trim();
  if (!insumo || !Number.isSafeInteger(insumoId)) throw new Error('Selecciona un insumo disponible.');
  if (!/^\d{1,12}(\.\d{1,4})?$/.test(cantidad) || Number(cantidad) <= 0)
    throw new Error('La cantidad debe ser mayor que cero y admitir hasta cuatro decimales.');
  if (Number(cantidad) > insumo.stockActual) throw new Error('La cantidad supera el stock disponible.');
  const motivo = String(values.motivo || '').trim();
  if (!motivo || motivo.length > 500) throw new Error('Escribe un motivo de hasta 500 caracteres.');
  return { insumoId, cantidad, motivo };
}
