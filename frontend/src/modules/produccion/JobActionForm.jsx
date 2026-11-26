import { useCallback } from 'react';
import { usersApi } from '../usuarios/userService';
import { jobsApi, printersApi } from './productionService';
import { useResource } from '../../shared/useResource';
import { jobCode } from '../../shared/format';
import { jobStates } from '../../shared/catalogs';
import { FormDialog } from '../../shared/ui/FormDialog';
import { Field } from '../../shared/ui/Field';
import { ResourceState } from '../../shared/ui/Feedback';
/**
 * Carga operadores activos o impresoras disponibles y envía la asignación elegida al servidor.
 *
 * @param {Object} props Trabajo, tipo de asignación y funciones de cierre y confirmación.
 * @returns {JSX.Element} Formulario de asignación de recursos.
 * @author Grupo 07
 */
export function AssignmentForm({ job, kind, onClose, onSaved }) {
  const operator = kind === 'operator';
  const loader = useCallback(signal => operator ? usersApi.operators(signal) : printersApi.list(signal), [operator]);
  const resource = useResource(loader);
  const items = (resource.data || []).filter(item => operator || item.estado === 'DISPONIBLE' || item.id === job.impresoraId);
  return <FormDialog title={operator ? 'Asignar operador' : 'Asignar impresora'} description={jobCode(job.id) + ' · ' + job.titulo}
    onClose={onClose} submitLabel="Guardar asignación" onSubmit={async values => {
      if (resource.loading || resource.error || !values.id) throw new Error('Selecciona una opción disponible.');
      await (operator ? jobsApi.assignOperator(job.id, values.id) : jobsApi.assignPrinter(job.id, values.id)); onSaved('Asignación actualizada.');
    }}>
    <ResourceState resource={resource}><Field name="id" label={operator ? 'Operador responsable' : 'Impresora disponible'} required
      defaultValue={String((operator ? job.operadorId : job.impresoraId) || '')}
      options={[{ value: '', label: 'Selecciona una opción' }, ...items.map(item => ({ value: String(item.id), label: operator ? item.nombreCompleto : item.nombre + ' · ' + item.tipo }))]} />
      {!items.length && <p className="form-note">No hay opciones disponibles.</p>}
      {!operator && <p className="form-note">La impresora quedará reservada para este trabajo.</p>}
    </ResourceState>
  </FormDialog>;
}
/**
 * Envía el estado de destino y exige un motivo al pausar un trabajo.
 *
 * @param {Object} props Trabajo, estado de destino y funciones de cierre y confirmación.
 * @returns {JSX.Element} Formulario para iniciar, pausar, reanudar o terminar.
 * @author Grupo 07
 */
export function JobStateForm({ job, target, onClose, onSaved }) {
  const pause = target === 'PAUSADO';
  return <FormDialog title={'Cambiar a «' + jobStates[target] + '»'} description={jobCode(job.id) + ' · ' + job.titulo} onClose={onClose}
    submitLabel={pause ? 'Pausar trabajo' : target === 'TERMINADO' ? 'Finalizar trabajo' : 'Iniciar trabajo'}
    onSubmit={async values => { await jobsApi.changeState(job.id, { estado: target, ...(pause ? { causaFallo: values.causaFallo.trim() } : {}) }); onSaved('Estado del trabajo actualizado.'); }}>
    {pause ? <Field name="causaFallo" label="Motivo de la pausa o fallo" multiline maxLength={1000} required />
      : <p>{target === 'TERMINADO' ? 'Se registrará la fecha de finalización y se liberará la impresora. El trabajo no podrá reabrirse.' : 'El trabajo debe tener un operador activo y una impresora asignados. El inicio se registrará automáticamente.'}</p>}
  </FormDialog>;
}
