import { ApiError, request } from '../../shared/api.js';
import { traceabilityMocks } from './traceabilityMocks.js';

export const consumptionResponsible = item => item?.nombreUsuario
  ?? item?.responsable
  ?? item?.nombreResponsable
  ?? item?.usuario
  ?? 'Sin registrar';

const endpoint = (id, suffix) => `/trabajos/${id}/${suffix}`;

async function getOrUseDemo(path, fallback) {
  try {
    return { data: await request(path), simulated: false };
  } catch (error) {
    if (error instanceof ApiError && [404, 405].includes(error.status)) {
      return { data: fallback, simulated: true };
    }
    throw error;
  }
}

export const traceabilityApi = {
  consumos: id => getOrUseDemo(endpoint(id, 'consumos'), traceabilityMocks.consumos),
  historial: id => getOrUseDemo(endpoint(id, 'historial'), traceabilityMocks.historial),
  costos: id => getOrUseDemo(endpoint(id, 'costos-materiales'), traceabilityMocks.costos),
};
