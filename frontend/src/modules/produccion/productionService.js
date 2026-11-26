import { request } from '../../shared/api.js';
export const jobsApi = {
  list: signal => request('/trabajos', { signal }),
  create: values => request('/trabajos', { method: 'POST', body: values }),
  assignOperator: (id, operadorId) => request(`/trabajos/${id}/operador`, { method: 'PUT', body: { operadorId: Number(operadorId) } }),
  assignPrinter: (id, impresoraId) => request(`/trabajos/${id}/impresora`, { method: 'PUT', body: { impresoraId: Number(impresoraId) } }),
  changeState: (id, values) => request(`/trabajos/${id}/estado`, { method: 'PUT', body: values }),
  remove: id => request(`/trabajos/${id}`, { method: 'DELETE' }),
};
export const printersApi = {
  list: signal => request('/impresoras', { signal }),
  save: (values, id) => request(id ? `/impresoras/${id}` : '/impresoras', { method: id ? 'PUT' : 'POST', body: values }),
  remove: id => request(`/impresoras/${id}`, { method: 'DELETE' }),
};

