import { request } from '../../shared/api.js';

export const recoveryApi = {
/**
 * Solicita instrucciones sin enviar un JWT, aunque exista una sesión anterior.
 *
 * @param {string} email Correo de la cuenta que solicita acceso.
 * @returns {Promise<Object>} Mensaje genérico de solicitud.
 * @author Grupo 07
 */
  requestLink: email => request('/auth/password/request', {
    method: 'POST', publicRequest: true, body: { email },
  }),
/**
 * Comprueba que el enlace permita mostrar el formulario sin consumirlo.
 *
 * @param {string} token Token aleatorio del enlace recibido.
 * @returns {Promise<Object>} Confirmación de vigencia.
 * @throws {ApiError} Si el enlace ya no es válido.
 * @author Grupo 07
 */
  validate: token => request('/auth/password/validate', {
    method: 'POST', publicRequest: true, body: { token },
  }),
/**
 * Envía el token y la nueva contraseña al endpoint público de restablecimiento.
 *
 * @param {Object} values Token y contraseña nueva; la confirmación se comprueba en el formulario.
 * @returns {Promise<Object>} Confirmación del cambio.
 * @throws {ApiError} Si el enlace es inválido o se rechaza la contraseña.
 * @author Grupo 07
 */
  reset: values => request('/auth/password/reset', {
    method: 'POST', publicRequest: true, body: values,
  }),
};
