import { useState } from 'react';
import { Printer, Plus, Pencil, Trash2, Wrench, Activity } from 'lucide-react';
import { useAuth } from '../auth/AuthProvider';
import { canManage } from '../../shared/permissions';
import { useNotice, useResource } from '../../shared/useResource';
import { includesText } from '../../shared/format';
import { printersApi } from './productionService';
import { PageHeader, StatCard } from '../../shared/ui/PageHeader';
import { Button } from '../../shared/ui/Button';
import { SearchField } from '../../shared/ui/SearchField';
import { StatusBadge } from '../../shared/ui/StatusBadge';
import { Alert, EmptyState, ResourceState } from '../../shared/ui/Feedback';
import { ConfirmDialog } from '../../shared/ui/FormDialog';
import { PrinterForm } from './PrinterForm';
export default function PrintersPage() {
  const { user } = useAuth();
  const admin = canManage(user);
  const resource = useResource(printersApi.list);
  const [query, setQuery] = useState('');
  const [dialog, setDialog] = useState(null);
  const [notice, notify] = useNotice();
  const items = resource.data || [];
  const filtered = items.filter(item => includesText(query, item.nombre, item.modelo, item.tipo));
  const saved = message => { notify(message); resource.reload(); };
  return <><PageHeader title="Impresoras del taller" description="Organiza tus equipos y su disponibilidad para producción.">
    {admin && <Button icon={Plus} onClick={() => setDialog({ type: 'form' })}>Nueva impresora</Button>}</PageHeader>
    <Alert success>{notice}</Alert><ResourceState resource={resource}>
      <div className="stats-grid three"><StatCard label="Disponibles" value={items.filter(item => item.estado === 'DISPONIBLE').length} detail="Listas para asignar" icon={Printer} tone="green" />
        <StatCard label="Ocupadas" value={items.filter(item => item.estado === 'OCUPADA').length} detail="Reservadas para un trabajo" icon={Activity} />
        <StatCard label="En mantenimiento" value={items.filter(item => item.estado === 'MANTENIMIENTO').length} detail="Fuera de producción" icon={Wrench} tone="purple" /></div>
      <div className="toolbar"><SearchField value={query} onChange={setQuery} placeholder="Buscar impresora o modelo…" /></div>
      {filtered.length ? <div className="cards-grid">{filtered.map(item => <article className="printer-card" key={item.id}>
        <div className="card-heading"><span className="eyebrow">{item.tipo}</span><StatusBadge value={item.estado} /></div>
        <div className={`machine-visual ${item.estado.toLowerCase()}`}><Printer size={80} strokeWidth={1} /><div className="machine-floor" /></div>
        <h3>{item.nombre}</h3><p className="subtle">{item.modelo || 'Modelo sin especificar'}</p><p className="machine-description">{item.descripcion || 'Sin descripción adicional.'}</p>
        {admin && <div className="card-actions"><Button variant="secondary" icon={Pencil} onClick={() => setDialog({ type: 'form', item })}>Editar impresora</Button>
          <Button variant="ghost danger-text" icon={Trash2} aria-label={`Eliminar ${item.nombre}`} onClick={() => setDialog({ type: 'delete', item })} /></div>}
      </article>)}</div> : <EmptyState title="Tu espacio de producción" description={items.length ? 'No hay impresoras que coincidan con la búsqueda.' : 'Registra las impresoras disponibles en el taller.'} />}
    </ResourceState>
    {dialog?.type === 'form' && <PrinterForm item={dialog.item} onClose={() => setDialog(null)} onSaved={saved} />}
    {dialog?.type === 'delete' && <ConfirmDialog title="Eliminar impresora" onClose={() => setDialog(null)} onConfirm={async () => {
      await printersApi.remove(dialog.item.id); saved('Impresora eliminada.');
    }}>Se eliminará «{dialog.item.nombre}». Las impresoras con trabajos asociados deben conservarse para mantener el historial.</ConfirmDialog>}
  </>;
}

