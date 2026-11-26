export const STAFF = ['ADMIN', 'OPERADOR'];
/**
 * Comprueba si la cuenta puede mostrar acciones administrativas; el servidor valida el permiso efectivo.
 *
 * @param {Object|null} user Cuenta autenticada.
 * @returns {boolean} true para ADMIN.
 * @author Grupo 07
 */
export const canManage = user => user?.rol === 'ADMIN';
/**
 * Identifica las cuentas con acceso a las vistas de personal del taller.
 *
 * @param {Object|null} user Cuenta autenticada.
 * @returns {boolean} true para ADMIN u OPERADOR.
 * @author Grupo 07
 */
export const isStaff = user => STAFF.includes(user?.rol);
/**
 * Determina si se muestra la creación de solicitudes de producción.
 *
 * @param {Object|null} user Cuenta autenticada.
 * @returns {boolean} true para ADMIN o CLIENTE.
 * @author Grupo 07
 */
export const canRequestJob = user => ['ADMIN', 'CLIENTE'].includes(user?.rol);
/**
 * Permite mostrar la eliminación de archivos al administrador o a su autor.
 *
 * @param {Object} user Cuenta autenticada.
 * @param {Object} file Metadatos que incluyen usuarioId.
 * @returns {boolean} Permiso de presentación; la API vuelve a comprobarlo.
 * @author Grupo 07
 */
export const canDeleteFile = (user, file) => canManage(user) || Number(file.usuarioId) === Number(user?.id);
/**
 * Comprueba si se muestran los cambios de estado al administrador o al operador asignado.
 *
 * @param {Object} user Cuenta autenticada.
 * @param {Object} job Trabajo que incluye operadorId.
 * @returns {boolean} Permiso de presentación para operar el trabajo.
 * @author Grupo 07
 */
export const canOperateJob = (user, job) => canManage(user) || (user?.rol === 'OPERADOR' && Number(job.operadorId) === Number(user.id));
/**
 * Obtiene las transiciones de producción disponibles sin reabrir un trabajo terminado.
 *
 * @param {Object} job Trabajo con su estado actual.
 * @returns {string[]} Estados de destino permitidos en la interfaz.
 * @author Grupo 07
 */
export function nextJobStates(job) {
  if (job.estado === 'PENDIENTE') return ['EN_PROCESO'];
  if (job.estado === 'EN_PROCESO') return ['PAUSADO', 'TERMINADO'];
  if (job.estado === 'PAUSADO') return ['EN_PROCESO'];
  return [];
}

