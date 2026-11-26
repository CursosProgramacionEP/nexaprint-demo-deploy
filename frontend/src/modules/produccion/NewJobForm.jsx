import { useCallback, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthProvider';
import { usersApi } from '../usuarios/userService';
import { filesApi } from '../archivos/fileService';
import { jobsApi } from './productionService';
import { useResource } from '../../shared/useResource';
import { FormDialog } from '../../shared/ui/FormDialog';
import { Field } from '../../shared/ui/Field';
import { ResourceState } from '../../shared/ui/Feedback';
/**
 * Crea una solicitud con archivo del cliente y permite al administrador seleccionar al solicitante.
 *
 * @param {Object} props Funciones de cierre y confirmación; la cuenta se obtiene del contexto.
 * @returns {JSX.Element} Formulario de solicitud de producción.
 * @author Grupo 07
 */
export function NewJobForm({ onClose, onSaved }) {
  const { user } = useAuth(), admin = user.rol === 'ADMIN';
  const [clientId, setClientId] = useState(admin ? '' : String(user.id));
  const loader = useCallback(async signal => {
    const [files, users] = await Promise.all([filesApi.list(signal), admin ? usersApi.list(signal) : Promise.resolve([])]);
    return { files, clients: users.filter(item => item.rol === 'CLIENTE' && item.activo) };
  }, [admin]);
  const resource = useResource(loader);
  const files = (resource.data?.files || []).filter(item => String(item.usuarioId) === clientId);
  return <FormDialog title="Nueva solicitud de trabajo" description="Vincula el proyecto con el cliente y su archivo." onClose={onClose} submitLabel="Crear solicitud"
    onSubmit={async values => {
      if (resource.loading || resource.error) throw new Error('Espera a que se cargue la información.');
      if (admin && !values.clienteId) throw new Error('Selecciona un cliente activo.');
      await jobsApi.create({ titulo: values.titulo.trim(), archivoId: values.archivoId ? Number(values.archivoId) : null,
        ...(admin ? { clienteId: Number(values.clienteId) } : {}) }); onSaved('Solicitud creada. Estado: pendiente.');
    }}>
    <ResourceState resource={resource}>
      <Field name="titulo" label="Título del trabajo" placeholder="Ej. Carcasa para sensor" maxLength={200} required />
      {admin && <Field name="clienteId" label="Cliente" value={clientId} onChange={event => setClientId(event.target.value)} required
        options={[{ value: '', label: 'Selecciona un cliente' }, ...(resource.data?.clients || []).map(item => ({ value: String(item.id), label: item.nombreCompleto + ' · ' + item.email }))]} />}
      <Field key={clientId} name="archivoId" label="Archivo del proyecto" defaultValue="" options={[{ value: '', label: 'Sin archivo asociado' },
        ...files.map(item => ({ value: String(item.id), label: item.nombreArchivo }))]} />
      <p className="form-note">Solo aparecen archivos del cliente seleccionado. Para cargar un nuevo archivo, ve a <Link to="/archivos" onClick={onClose}>Archivos</Link>.</p>
    </ResourceState>
  </FormDialog>;
}
