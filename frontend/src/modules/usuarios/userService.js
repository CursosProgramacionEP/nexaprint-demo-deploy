import { request } from '../../shared/api.js';
export const usersApi = {
  list: signal => request('/usuarios', { signal }),
  operators: signal => request('/usuarios/operadores', { signal }),
  update: (id, values) => request(`/usuarios/${id}`, { method: 'PUT', body: values }),
  deactivate: id => request(`/usuarios/${id}`, { method: 'DELETE' }),
};

