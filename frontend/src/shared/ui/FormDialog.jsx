import { useState } from 'react';
import { Dialog } from './Dialog';
import { Button } from './Button';
import { Alert } from './Feedback';
/**
 * Centraliza el envío de formularios modales, bloquea envíos repetidos y muestra errores de validación.
 *
 * @param {Object} props Título, controles hijos y funciones de envío y cierre.
 * @returns {JSX.Element} Formulario modal reutilizable.
 * @author Grupo 07
 */
export function FormDialog({ title, description, children, onClose, onSubmit, submitLabel = 'Guardar cambios', danger = false }) {
  const [busy, setBusy] = useState(false), [error, setError] = useState('');
/**
 * Convierte el formulario a valores, espera el guardado y cierra el diálogo solo cuando la operación termina.
 *
 * @param {Event} event Evento de envío del formulario.
 * @returns {Promise<void>} Guarda o presenta el error sin perder los campos.
 * @author Grupo 07
 */
  async function submit(event) {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(event.currentTarget));
    setError(''); setBusy(true);
    try { await onSubmit(values); onClose(); }
    catch (failure) { setError(failure.message || 'No se pudo guardar. Inténtalo de nuevo.'); }
    finally { setBusy(false); }
  }
  return <Dialog title={title} description={description} onClose={onClose} busy={busy}>
    <form onSubmit={submit}><fieldset disabled={busy} className="form-fields">{children}</fieldset><Alert>{error}</Alert>
      <div className="dialog-actions"><Button variant="secondary" disabled={busy} onClick={onClose}>Cancelar</Button>
        <Button type="submit" variant={danger ? 'danger' : 'primary'} busy={busy}>{busy ? 'Guardando…' : submitLabel}</Button></div>
    </form>
  </Dialog>;
}
export function ConfirmDialog({ title, children, onClose, onConfirm, submitLabel = 'Eliminar' }) {
  return <FormDialog title={title} onClose={onClose} onSubmit={onConfirm} submitLabel={submitLabel} danger><p>{children}</p></FormDialog>;
}
