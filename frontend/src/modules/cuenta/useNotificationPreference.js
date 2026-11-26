import { useState } from 'react';

/**
 * Conserva por usuario la preferencia local de mostrar notificaciones.
 *
 * @param {number|string} userId Identificador de la cuenta.
 * @returns {Object} Estado enabled y función update.
 * @author Grupo 07
 */
export function useNotificationPreference(userId) {
  const key = 'nexaprint_notifications_' + userId;
  const [enabled, setEnabled] = useState(() => {
    try { return localStorage.getItem(key) !== 'off'; }
    catch { return true; }
  });
/**
 * Actualiza la preferencia en memoria y en el navegador cuando el almacenamiento está disponible.
 *
 * @param {boolean} value Nuevo estado de las notificaciones.
 * @author Grupo 07
 */
  function update(value) {
    setEnabled(value);
    try { localStorage.setItem(key, value ? 'on' : 'off'); }
    catch { /* La preferencia sigue vigente en esta sesión. */ }
  }
  return { enabled, update };
}
