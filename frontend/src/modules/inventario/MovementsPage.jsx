import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { ArrowDownLeft, ArrowUpRight } from 'lucide-react';
import { useResource } from '../../shared/useResource';
import { inventoryApi } from './inventoryService';
import { date, includesText, number } from '../../shared/format';
import { PageHeader } from '../../shared/ui/PageHeader';
import { SearchField } from '../../shared/ui/SearchField';
import { Field } from '../../shared/ui/Field';
import { EmptyState, ResourceState } from '../../shared/ui/Feedback';

export default function MovementsPage() {
  const resource = useResource(inventoryApi.movements);
  const [params, setParams] = useSearchParams();
  const [query, setQuery] = useState('');
  const items = resource.data || [];
  const itemOptions = [...new Map(items.map(item => [item.insumoId, { value: String(item.insumoId), label: item.nombreInsumo }])).values()];
  const selected = params.get('insumo') || '';
  const filtered = items.filter(item => (!selected || String(item.insumoId) === selected) && includesText(query, item.nombreInsumo, item.nombreUsuario, item.motivo));
  return <><PageHeader title="Movimientos de inventario" description="Cada entrada, salida y ajuste, con su responsable y fecha." />
    <ResourceState resource={resource}>
      <div className="toolbar"><SearchField value={query} onChange={setQuery} placeholder="Buscar material, motivo o responsable…" />
        <Field label="Insumo" className="compact" value={selected} onChange={event => setParams(event.target.value ? { insumo: event.target.value } : {})}
          options={[{ value: '', label: 'Todos los insumos' }, ...itemOptions]} /></div>
      {filtered.length ? <div className="table-wrap"><table><caption className="sr-only">Historial de movimientos</caption><thead><tr><th>Insumo / motivo</th><th>Movimiento</th><th>Cantidad</th><th>Saldo</th><th>Responsable</th><th>Fecha</th></tr></thead>
        <tbody>{filtered.map(item => <tr key={item.id}><td><strong>{item.nombreInsumo}</strong><small>{item.motivo}</small></td>
          <td><span className={`movement-type ${item.cantidad > 0 ? 'positive' : 'negative'}`}>{item.cantidad > 0 ? <ArrowDownLeft size={16} /> : <ArrowUpRight size={16} />}{item.tipo}</span></td>
          <td className="numeric">{item.cantidad > 0 ? '+' : ''}{number(item.cantidad)}</td><td>{number(item.stockAnterior)} → <strong>{number(item.stockPosterior)}</strong></td>
          <td>{item.nombreUsuario}</td><td className="date-cell">{date(item.fecha)}</td></tr>)}</tbody></table></div>
        : <EmptyState title="No hay movimientos para mostrar" description="Los movimientos se registran al crear, ajustar o dar de baja un insumo." />}
    </ResourceState></>;
}

