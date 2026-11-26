import { FormDialog } from '../../shared/ui/FormDialog';
import { Field } from '../../shared/ui/Field';
import { options, roles } from '../../shared/catalogs';
import { usersApi } from './userService';
/**
 * Edita el nombre, rol y estado sin permitir que el administrador se retire su propio acceso.
 *
 * @param {Object} props Cuenta editada, cuenta actual y funciones de cierre y confirmación.
 * @returns {JSX.Element} Formulario de administración de una cuenta.
 * @author Grupo 07
 */
export function UserForm({ item, currentUser, onClose, onSaved }) {
  const own = currentUser.id === item.id;
  return <FormDialog title="Editar usuario" description={item.email} onClose={onClose} onSubmit={async values => {
    await usersApi.update(item.id, { nombreCompleto: values.nombreCompleto.trim(),
      rol: own ? item.rol : values.rol, activo: own ? item.activo : values.activo === 'true' });
    onSaved('Usuario actualizado.');
  }}>
    <Field name="nombreCompleto" label="Nombre completo" defaultValue={item.nombreCompleto} maxLength={150} required />
    <div className="form-grid"><Field name="rol" label="Rol" defaultValue={item.rol} options={options(roles)} disabled={own} />
      <Field name="activo" label="Estado" defaultValue={String(item.activo)} disabled={own} options={[{ value: 'true', label: 'Activo' }, { value: 'false', label: 'Inactivo' }]} /></div>
    {own && <p className="form-note">Puedes editar tu nombre. No puedes quitarte el acceso administrativo ni desactivar tu propia cuenta.</p>}
    <p className="form-note">Los cambios de rol y estado se aplican también a las sesiones abiertas.</p>
  </FormDialog>;
}

