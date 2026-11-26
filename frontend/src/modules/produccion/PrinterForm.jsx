import { FormDialog } from '../../shared/ui/FormDialog';
import { Field } from '../../shared/ui/Field';
import { printersApi } from './productionService';
export function PrinterForm({ item, onClose, onSaved }) {
  const busy = item?.estado === 'OCUPADA';
  const states = busy ? [{ value: 'OCUPADA', label: 'Ocupada por un trabajo' }] :
    [{ value: 'DISPONIBLE', label: 'Disponible' }, { value: 'MANTENIMIENTO', label: 'En mantenimiento' }];
  return <FormDialog title={item ? 'Editar impresora' : 'Nueva impresora'} onClose={onClose} onSubmit={async values => {
    await printersApi.save({ ...values, nombre: values.nombre.trim(), ...(busy ? {} : { estado: values.estado }) }, item?.id);
    onSaved('Impresora guardada.');
  }}>
    <Field name="nombre" label="Nombre" defaultValue={item?.nombre || ''} maxLength={200} required placeholder="Ej. Estación 01" />
    <div className="form-grid"><Field name="tipo" label="Tecnología" options={[{ value: 'FDM', label: 'Filamento · FDM' }, { value: 'RESINA', label: 'Resina' }]} defaultValue={item?.tipo || 'FDM'} />
      <Field name="modelo" label="Modelo" defaultValue={item?.modelo || ''} maxLength={255} example="Creality Ender 3" /></div>
    <Field name="descripcion" label="Descripción" multiline defaultValue={item?.descripcion || ''} maxLength={255} />
    <Field name="estado" label="Estado" options={states} defaultValue={item?.estado || 'DISPONIBLE'} disabled={busy} />
    {busy && <p className="form-note">El estado está vinculado a un trabajo y no se puede modificar desde aquí.</p>}
  </FormDialog>;
}

