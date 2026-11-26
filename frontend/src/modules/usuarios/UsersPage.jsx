import { useState } from 'react';
import { Pencil, UserX, Users, ShieldCheck, UserCheck } from 'lucide-react';
import { useAuth } from '../auth/AuthProvider';
import { useNotice, useResource } from '../../shared/useResource';
import { usersApi } from './userService';
import { roles, options } from '../../shared/catalogs';
import { initials, includesText, date } from '../../shared/format';
import { PageHeader, StatCard } from '../../shared/ui/PageHeader';
import { Button } from '../../shared/ui/Button';
import { Field } from '../../shared/ui/Field';
import { SearchField } from '../../shared/ui/SearchField';
import { Alert, EmptyState, ResourceState } from '../../shared/ui/Feedback';
import { ConfirmDialog } from '../../shared/ui/FormDialog';
import { UserForm } from './UserForm';

export default function UsersPage() {
  const { user, refresh } = useAuth();
  const resource = useResource(usersApi.list);
  const [query, setQuery] = useState('');
  const [role, setRole] = useState('');
  const [dialog, setDialog] = useState(null);
  const [notice, notify] = useNotice();
  const users = resource.data || [];
  const filtered = users.filter(item => (!role || item.rol === role) && includesText(query, item.nombreCompleto, item.email));
  const saved = message => { notify(message); resource.reload(); refresh(); };
  return <><PageHeader eyebrow="ADMINISTRACIÓN" title="Usuarios y permisos" description="Un acceso adecuado para cada persona de tu taller." />
    <Alert success>{notice}</Alert><ResourceState resource={resource}>
      <div className="stats-grid three"><StatCard label="Usuarios" value={users.length} detail="Cuentas registradas" icon={Users} />
        <StatCard label="Cuentas activas" value={users.filter(item => item.activo).length} detail="Con acceso habilitado" icon={UserCheck} tone="green" />
        <StatCard label="Administradores" value={users.filter(item => item.rol === 'ADMIN' && item.activo).length} detail="Responsables de la gestión" icon={ShieldCheck} tone="purple" /></div>
      <div className="toolbar"><SearchField value={query} onChange={setQuery} placeholder="Buscar por nombre o correo…" />
        <Field label="Rol" className="compact" options={[{ value: '', label: 'Todos los roles' }, ...options(roles)]} value={role} onChange={event => setRole(event.target.value)} /></div>
      <p className="form-note">Las nuevas personas se registran como clientes. Aquí puedes asignarles el rol de operador o administrador.</p>
      {filtered.length ? <div className="table-wrap"><table><caption className="sr-only">Usuarios registrados</caption><thead><tr><th>Usuario</th><th>Rol</th><th>Estado</th><th>Registro</th><th>Acciones</th></tr></thead>
        <tbody>{filtered.map(item => <tr key={item.id}><td><div className="person-cell"><span className="avatar">{initials(item.nombreCompleto)}</span><div><strong>{item.nombreCompleto}{item.id === user.id ? ' (tú)' : ''}</strong><small>{item.email}</small></div></div></td>
          <td><span className="role-pill">{roles[item.rol]}</span></td><td><span className={`badge ${item.activo ? 'green' : 'muted'}`}><i />{item.activo ? 'Activo' : 'Inactivo'}</span></td>
          <td className="date-cell">{date(item.fechaCreacion)}</td><td><div className="button-row"><Button variant="ghost" icon={Pencil} aria-label={`Editar ${item.nombreCompleto}`} onClick={() => setDialog({ type: 'edit', item })} />
            {item.activo && item.id !== user.id && <Button variant="ghost danger-text" icon={UserX} aria-label={`Desactivar ${item.nombreCompleto}`} onClick={() => setDialog({ type: 'delete', item })} />}</div></td></tr>)}</tbody></table></div>
        : <EmptyState title="No encontramos usuarios" description="Prueba otra búsqueda o cambia el filtro de rol." />}
    </ResourceState>
    {dialog?.type === 'edit' && <UserForm item={dialog.item} currentUser={user} onClose={() => setDialog(null)} onSaved={saved} />}
    {dialog?.type === 'delete' && <ConfirmDialog title="Desactivar cuenta" submitLabel="Desactivar" onClose={() => setDialog(null)}
      onConfirm={async () => { await usersApi.deactivate(dialog.item.id); saved('Cuenta desactivada.'); }}>
      «{dialog.item.nombreCompleto}» perderá el acceso. Sus archivos y registros históricos se conservarán.
    </ConfirmDialog>}
  </>;
}

