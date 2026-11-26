import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Plus, Boxes, AlertTriangle, PackageX } from 'lucide-react';
import { useAuth } from '../auth/AuthProvider';
import { canManage } from '../../shared/permissions';
import { useNotice, useResource } from '../../shared/useResource';
import { inventoryApi } from './inventoryService';
import { includesText } from '../../shared/format';
import { categories, options } from '../../shared/catalogs';
import { PageHeader, StatCard } from '../../shared/ui/PageHeader';
import { Button } from '../../shared/ui/Button';
import { Field } from '../../shared/ui/Field';
import { SearchField } from '../../shared/ui/SearchField';
import { Alert, EmptyState, ResourceState } from '../../shared/ui/Feedback';
import { ConfirmDialog } from '../../shared/ui/FormDialog';
import { SupplyCard } from './SupplyCard';
import { SupplyForm } from './SupplyForm';
import { MovementForm } from './MovementForm';

export default function InventoryPage() {
  const { user } = useAuth();
  const admin = canManage(user);
  const resource = useResource(inventoryApi.list);
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState('');
  const [params, setParams] = useSearchParams();
  const alertsOnly = params.get('alertas') === '1';
  const [dialog, setDialog] = useState(null);
  const [notice, notify] = useNotice();
  const items = resource.data || [];
  const low = items.filter(item => item.stockActual <= item.stockMinimo);
  const filtered = items.filter(item => includesText(query, item.nombre, categories[item.categoria]) &&
    (!category || item.categoria === category) && (!alertsOnly || item.stockActual <= item.stockMinimo));
  const saved = message => { notify(message); resource.reload(); };
  return <>
    <PageHeader title="Inventario" description="Materiales disponibles, movimientos claros y alertas a tiempo.">
      {admin && <Button icon={Plus} onClick={() => setDialog({ type: 'form' })}>Nuevo insumo</Button>}
    </PageHeader>
    <Alert success>{notice}</Alert>
    <ResourceState resource={resource}>
      <div className="stats-grid three"><StatCard label="Insumos registrados" value={items.length} detail="En tu almacén" icon={Boxes} />
        <StatCard label="Necesitan reposición" value={low.length} detail="Stock igual o menor al mínimo" icon={AlertTriangle} tone="amber" />
        <StatCard label="Sin existencias" value={items.filter(item => item.stockActual === 0).length} detail="Prioridad de abastecimiento" icon={PackageX} tone="rose" /></div>
      <div className="toolbar"><SearchField value={query} onChange={setQuery} placeholder="Buscar insumo…" />
        <Field label="Categoría" className="compact" options={[{ value: '', label: 'Todas las categorías' }, ...options(categories)]} value={category} onChange={event => setCategory(event.target.value)} />
        <label className="check-filter"><input type="checkbox" checked={alertsOnly} onChange={event => setParams(event.target.checked ? { alertas: '1' } : {})} /> Solo alertas de stock</label>
      </div>
      <div className="section-heading"><h2>Almacén de insumos</h2><span>{filtered.length} {filtered.length === 1 ? 'insumo encontrado' : 'insumos encontrados'}</span></div>
      {filtered.length ? <div className="cards-grid">{filtered.map(item => <SupplyCard key={item.id} item={item} admin={admin}
        onEdit={() => setDialog({ type: 'form', item })} onMove={() => setDialog({ type: 'move', item })} onDelete={() => setDialog({ type: 'delete', item })} />)}</div>
        : <EmptyState title={items.length ? 'No encontramos coincidencias' : 'Tu almacén comienza aquí'} description={items.length ? 'Prueba otra búsqueda o cambia los filtros.' : 'Registra los materiales que utiliza tu taller para controlar sus existencias.'} />}
    </ResourceState>
    {dialog?.type === 'form' && <SupplyForm item={dialog.item} onClose={() => setDialog(null)} onSaved={saved} />}
    {dialog?.type === 'move' && <MovementForm item={dialog.item} onClose={() => setDialog(null)} onSaved={saved} />}
    {dialog?.type === 'delete' && <ConfirmDialog title="Eliminar insumo" onClose={() => setDialog(null)} onConfirm={async () => { await inventoryApi.remove(dialog.item.id); saved('Insumo eliminado. Su historial se conserva.'); }}>
      Se eliminará «{dialog.item.nombre}» del inventario. La baja quedará registrada en los movimientos.
    </ConfirmDialog>}
  </>;
}

