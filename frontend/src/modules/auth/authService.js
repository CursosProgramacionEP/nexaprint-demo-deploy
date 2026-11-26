import { request } from '../../shared/api';
export const authService = {
  login: values => request('/auth/login', { method: 'POST', body: values, publicRequest: true }),
  register: values => request('/auth/register', { method: 'POST', body: values, publicRequest: true }),
  me: signal => request('/usuarios/me', { signal }),
};

